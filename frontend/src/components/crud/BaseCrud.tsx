import React, { useState, useEffect, useCallback } from 'react';
import { 
  Button, 
  Table, 
  Space, 
  Modal, 
  Form, 
  Input, 
  message, 
  Popconfirm, 
  Card, 
  Spin, 
  Select, 
  DatePicker, 
  Tag,
  Tooltip,
  Dropdown,
  Menu,
  Badge
} from 'antd';
import { 
  PlusOutlined, 
  EditOutlined, 
  DeleteOutlined, 
  SearchOutlined, 
  FilterOutlined,
  ReloadOutlined,
  MoreOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { FilterDropdownProps } from 'antd/lib/table/interface';

export interface QueryParams {
  current?: number;
  pageSize?: number;
  sortField?: string;
  sortOrder?: 'ascend' | 'descend';
  [key: string]: any;
}

export interface TableListResponse<T> {
  data: T[];
  total: number;
  current: number;
  pageSize: number;
}

export interface BaseCrudProps<T> {
  title: string;
  columns: any[];
  fetchItems: (params?: QueryParams) => Promise<TableListResponse<T> | T[]>;
  fetchItem: (id: string) => Promise<T>;
  createItem: (item: Partial<T>) => Promise<T>;
  updateItem: (id: string, item: Partial<T>) => Promise<T>;
  deleteItem: (id: string | string[]) => Promise<void>;
  batchDeleteItems?: (ids: string[]) => Promise<void>;
  batchUpdateStatus?: (ids: string[], status: any) => Promise<void>;
  formFields: (form: any, isEdit?: boolean) => React.ReactNode;
  initialValues?: Partial<T>;
  rowKey: string;
  loading?: boolean;
  searchFields?: {
    key: string;
    label: string;
    type: 'input' | 'select' | 'date' | 'daterange' | 'number';
    options?: { label: string; value: any }[];
  }[];
  showBatchActions?: boolean;
  statusOptions?: { label: string; value: any; color?: string }[];
  exportData?: (params?: QueryParams) => Promise<void>;
  importTemplate?: () => Promise<void>;
  onRowClick?: (record: T) => void;
  scroll?: { x?: number | string; y?: number | string };
  tableProps?: Record<string, any>;
  showSearch?: boolean;
  showCreateButton?: boolean;
  customActions?: React.ReactNode[];
  refreshKey?: string | number;
}

function BaseCrud<T extends Record<string, any>>({
  title,
  columns,
  fetchItems,
  fetchItem,
  createItem,
  updateItem,
  deleteItem,
  batchDeleteItems,
  batchUpdateStatus,
  formFields,
  initialValues = {},
  rowKey,
  loading = false,
  searchFields = [],
  showBatchActions = true,
  statusOptions = [],
  exportData,
  importTemplate,
  onRowClick,
  scroll = { x: 'max-content' },
  tableProps = {},
  showSearch = true,
  showCreateButton = true,
  customActions = [],
  refreshKey,
}: BaseCrudProps<T>) {
  const [form] = Form.useForm();
  const [searchForm] = Form.useForm();
  const [data, setData] = useState<T[]>([]);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [searchParams, setSearchParams] = useState<QueryParams>({
    current: 1,
    pageSize: 10,
  });
  const [total, setTotal] = useState(0);
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [filters, setFilters] = useState<Record<string, any>>({});
  const [sorter, setSorter] = useState<{ field?: string; order?: 'ascend' | 'descend' }>({});
  const [searchExpanded, setSearchExpanded] = useState(false);

  const loadData = useCallback(async () => {
    try {
      setIsLoading(true);
      const params: QueryParams = {
        ...searchParams,
        ...filters,
        ...(sorter.field && {
          sortField: sorter.field,
          sortOrder: sorter.order,
        }),
      };

      const result = await fetchItems(params);
      
      // Handle both array and paginated response
      if (Array.isArray(result)) {
        setData(result);
        setTotal(result.length);
      } else {
        setData(result.data);
        setTotal(result.total);
        setSearchParams(prev => ({
          ...prev,
          current: result.current,
          pageSize: result.pageSize,
        }));
      }
    } catch (error) {
      console.error('Error loading data:', error);
      message.error(error instanceof Error ? error.message : 'Failed to load data');
    } finally {
      setIsLoading(false);
    }
  }, [fetchItems, searchParams, filters, sorter]);

  useEffect(() => {
    loadData();
  }, [loadData, refreshKey]);

  const handleTableChange = (pagination: any, filters: any, sorter: any) => {
    setSearchParams(prev => ({
      ...prev,
      current: pagination.current,
      pageSize: pagination.pageSize,
    }));
    
    if (sorter.field) {
      setSorter({
        field: sorter.field,
        order: sorter.order,
      });
    }
    
    // Handle filters
    const newFilters: Record<string, any> = {};
    Object.entries(filters).forEach(([key, value]) => {
      if (value) {
        newFilters[key] = Array.isArray(value) ? value : [value];
      }
    });
    setFilters(newFilters);
  };

  const handleSearch = (values: any) => {
    const newFilters: Record<string, any> = {};
    
    Object.entries(values).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') {
        // Handle date range
        if (key.endsWith('Range') && Array.isArray(value) && value.length === 2) {
          const [start, end] = value;
          if (start) newFilters[`${key}Start`] = dayjs(start).startOf('day').toISOString();
          if (end) newFilters[`${key}End`] = dayjs(end).endOf('day').toISOString();
        } else {
          newFilters[key] = value;
        }
      }
    });
    
    setFilters(newFilters);
    setSearchParams(prev => ({
      ...prev,
      current: 1, // Reset to first page on new search
    }));
  };

  const resetSearch = () => {
    searchForm.resetFields();
    setFilters({});
    setSearchParams({
      current: 1,
      pageSize: searchParams.pageSize || 10,
    });
  };

  const rowSelection = showBatchActions
    ? {
        selectedRowKeys,
        onChange: (selectedKeys: React.Key[]) => setSelectedRowKeys(selectedKeys),
        selections: [
          Table.SELECTION_ALL,
          Table.SELECTION_INVERT,
          Table.SELECTION_NONE,
        ],
      }
    : undefined;

  const handleBatchDelete = async () => {
    if (selectedRowKeys.length === 0) {
      message.warning('Please select items to delete');
      return;
    }

    try {
      if (batchDeleteItems) {
        await batchDeleteItems(selectedRowKeys as string[]);
      } else {
        await Promise.all(selectedRowKeys.map(id => deleteItem(id as string)));
      }
      message.success(`Successfully deleted ${selectedRowKeys.length} items`);
      setSelectedRowKeys([]);
      loadData();
    } catch (error) {
      console.error('Error deleting items:', error);
      message.error('Failed to delete selected items');
    }
  };

  const handleBatchUpdateStatus = async (status: any) => {
    if (selectedRowKeys.length === 0) {
      message.warning('Please select items to update');
      return;
    }

    try {
      if (batchUpdateStatus) {
        await batchUpdateStatus(selectedRowKeys as string[], status);
        message.success(`Successfully updated status for ${selectedRowKeys.length} items`);
        setSelectedRowKeys([]);
        loadData();
      }
    } catch (error) {
      console.error('Error updating status:', error);
      message.error('Failed to update status for selected items');
    }
  };

  const handleCreate = () => {
    form.setFieldsValue(initialValues);
    setEditingId(null);
    setIsModalVisible(true);
  };

  const handleEdit = async (id: string) => {
    try {
      setIsLoading(true);
      const item = await fetchItem(id);
      form.setFieldsValue({
        ...initialValues,
        ...item,
        // Handle date fields if any
        ...(Object.entries(item).reduce((acc, [key, value]) => {
          if (value && (key.endsWith('Date') || key.endsWith('At'))) {
            acc[key] = value ? dayjs(value) : null;
          }
          return acc;
        }, {} as Record<string, any>)),
      });
      setEditingId(id);
      setIsModalVisible(true);
    } catch (error) {
      console.error('Error loading item:', error);
      message.error(error instanceof Error ? error.message : 'Failed to load item');
    } finally {
      setIsLoading(false);
    }
  };

  const handleDelete = async (id: string) => {
    try {
      await deleteItem(id);
      message.success('Item deleted successfully');
      loadData();
    } catch (error) {
      console.error('Error deleting item:', error);
      message.error(error instanceof Error ? error.message : 'Failed to delete item');
    }
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      setIsLoading(true);

      // Process form values (e.g., convert date objects to ISO strings)
      const processedValues = Object.entries(values).reduce((acc, [key, value]) => {
        // Handle date fields
        if (value && (key.endsWith('Date') || key.endsWith('At'))) {
          acc[key] = dayjs(value as any).toISOString();
        } else if (value === '') {
          // Convert empty strings to null for optional fields
          acc[key] = null;
        } else {
          acc[key] = value;
        }
        return acc;
      }, {} as Record<string, any>);

      if (editingId) {
        await updateItem(editingId, processedValues);
        message.success('Item updated successfully');
      } else {
        await createItem(processedValues);
        message.success('Item created successfully');
      }

      setIsModalVisible(false);
      loadData();
    } catch (error) {
      console.error('Form submission error:', error);
      if (error instanceof Error) {
        message.error(error.message || 'An error occurred');
      }
    } finally {
      setIsLoading(false);
    }
  };

  // Process columns to add filters, sorters, and renderers
  const processedColumns = columns.map(column => {
    // Add default sorter and filters if not specified
    const result = { ...column };
    
    // Add default sorter
    if (result.sorter === undefined && result.dataIndex) {
      result.sorter = true;
    }
    
    // Add default filter for status/enum fields
    if (result.dataIndex && statusOptions.length > 0 && 
        (result.dataIndex === 'status' || result.key === 'status')) {
      result.filters = statusOptions.map(option => ({
        text: option.label,
        value: option.value,
      }));
      result.render = (value: any) => {
        const status = statusOptions.find(opt => opt.value === value);
        return status ? (
          <Tag color={status.color || 'default'}>{status.label}</Tag>
        ) : value;
      };
    }
    
    // Add date formatting for date fields
    if (result.dataIndex && (result.dataIndex.endsWith('Date') || result.dataIndex.endsWith('At'))) {
      const originalRender = result.render;
      result.render = (value: any, record: T, index: number) => {
        if (!value) return '-';
        const formatted = dayjs(value).format('YYYY-MM-DD HH:mm');
        return originalRender ? originalRender(formatted, record, index) : formatted;
      };
    }
    
    return result;
  });

  // Add action column
  const actionColumn = {
    title: 'Actions',
    key: 'actions',
    fixed: 'right',
    width: 120,
    render: (_: any, record: T) => {
      const items = [
        {
          key: 'edit',
          label: 'Edit',
          icon: <EditOutlined />,
          onClick: () => handleEdit(record[rowKey] as string),
        },
        {
          key: 'delete',
          label: 'Delete',
          icon: <DeleteOutlined />,
          danger: true,
          onClick: () => {
            Modal.confirm({
              title: 'Confirm Delete',
              content: 'Are you sure you want to delete this item?',
              okText: 'Delete',
              okType: 'danger',
              cancelText: 'Cancel',
              onOk: () => handleDelete(record[rowKey] as string),
            });
          },
        },
      ];

      return (
        <Space size="middle">
          <Dropdown menu={{ items }} trigger={['click']}>
            <Button type="text" icon={<MoreOutlined />} />
          </Dropdown>
        </Space>
      );
    },
  };

  const allColumns = [...processedColumns, actionColumn];
  
  // Add row selection if batch actions are enabled
  const rowSelectionProps = showBatchActions ? {
    rowSelection,
    rowClassName: (record: T) => 
      selectedRowKeys.includes(record[rowKey] as any) ? 'ant-table-row-selected' : '',
  } : {};

  // Render search form
  const renderSearchForm = () => {
    if (searchFields.length === 0) return null;

    return (
      <Form form={searchForm} layout="inline" onFinish={handleSearch}>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '16px', marginBottom: '16px' }}>
          {searchFields.map((field, index) => {
            // Only show a few fields by default, show more when expanded
            if (!searchExpanded && index >= 3) return null;
            
            let fieldComponent;
            const style = { width: '200px' };
            
            switch (field.type) {
              case 'select':
                fieldComponent = (
                  <Select
                    style={style}
                    placeholder={`Select ${field.label}`}
                    options={field.options}
                    allowClear
                  />
                );
                break;
                
              case 'date':
                fieldComponent = (
                  <DatePicker 
                    style={style} 
                    placeholder={`Select ${field.label}`} 
                    format="YYYY-MM-DD"
                  />
                );
                break;
                
              case 'daterange':
                fieldComponent = (
                  <DatePicker.RangePicker 
                    style={{ width: '250px' }} 
                    placeholder={['Start Date', 'End Date']}
                    format="YYYY-MM-DD"
                  />
                );
                break;
                
              case 'number':
                fieldComponent = (
                  <Input 
                    type="number" 
                    style={style} 
                    placeholder={`Enter ${field.label}`} 
                  />
                );
                break;
                
              default: // input
                fieldComponent = (
                  <Input 
                    style={style} 
                    placeholder={`Search ${field.label}`} 
                    allowClear 
                  />
                );
            }
            
            return (
              <Form.Item name={field.key} key={field.key} style={{ marginBottom: '16px' }}>
                {fieldComponent}
              </Form.Item>
            );
          })}
          
          <Form.Item style={{ marginBottom: '16px' }}>
            <Space>
              <Button type="primary" htmlType="submit" icon={<SearchOutlined />}>
                Search
              </Button>
              <Button onClick={resetSearch} icon={<ReloadOutlined />}>
                Reset
              </Button>
              {searchFields.length > 3 && (
                <Button 
                  type="link" 
                  onClick={() => setSearchExpanded(!searchExpanded)}
                  icon={searchExpanded ? <CloseCircleOutlined /> : <FilterOutlined />}
                >
                  {searchExpanded ? 'Less' : 'More'} Filters
                </Button>
              )}
            </Space>
          </Form.Item>
        </div>
      </Form>
    );
  };

  // Batch action menu
  const batchActionMenu = (
    <Menu>
      {statusOptions.map(option => (
        <Menu.Item 
          key={option.value} 
          icon={option.value === 'ACTIVE' ? <CheckCircleOutlined /> : <CloseCircleOutlined />}
          onClick={() => handleBatchUpdateStatus(option.value)}
        >
          Set as {option.label}
        </Menu.Item>
      ))}
      <Menu.Divider />
      <Menu.Item 
        key="delete" 
        danger 
        icon={<DeleteOutlined />}
        onClick={handleBatchDelete}
      >
        Delete Selected
      </Menu.Item>
    </Menu>
  );

  return (
    <div className="base-crud-container">
      <Card
        title={title}
        extra={
          <Space>
            {showSearch && (
              <Input
                placeholder="Quick search..."
                prefix={<SearchOutlined />}
                onChange={e => {
                  setSearchParams(prev => ({
                    ...prev,
                    search: e.target.value,
                    current: 1, // Reset to first page on search
                  }));
                }}
                style={{ width: 250 }}
                allowClear
              />
            )}
            
            {showCreateButton && (
              <Button
                type="primary"
                icon={<PlusOutlined />}
                onClick={handleCreate}
              >
                Add New
              </Button>
            )}
            
            {customActions}
            
            <Button
              icon={<ReloadOutlined />}
              onClick={loadData}
              loading={isLoading}
            >
              Refresh
            </Button>
          </Space>
        }
        bodyStyle={{ paddingTop: 0 }}
      >
        {renderSearchForm()}
        
        <div style={{ marginBottom: 16 }}>
          {selectedRowKeys.length > 0 && (
            <Space>
              <Badge count={selectedRowKeys.length} style={{ backgroundColor: '#1890ff' }} />
              <span>Selected {selectedRowKeys.length} items</span>
              {batchUpdateStatus && (
                <Dropdown overlay={batchActionMenu}>
                  <Button>
                    Batch Actions <MoreOutlined />
                  </Button>
                </Dropdown>
              )}
              <Button 
                danger 
                icon={<DeleteOutlined />} 
                onClick={handleBatchDelete}
                disabled={!batchDeleteItems && !deleteItem}
              >
                Delete Selected
              </Button>
              <Button type="link" onClick={() => setSelectedRowKeys([])}>
                Clear Selection
              </Button>
            </Space>
          )}
        </div>
        
        <Spin spinning={isLoading || loading}>
          <Table
            {...tableProps}
            columns={allColumns}
            dataSource={data}
            rowKey={rowKey}
            pagination={{
              current: searchParams.current,
              pageSize: searchParams.pageSize,
              total,
              showSizeChanger: true,
              showQuickJumper: true,
              showTotal: (total, range) => `Showing ${range[0]}-${range[1]} of ${total} items`,
              pageSizeOptions: ['10', '20', '50', '100'],
            }}
            onChange={handleTableChange}
            scroll={scroll}
            onRow={onRowClick ? (record) => ({
              onClick: () => onRowClick(record),
              style: { cursor: 'pointer' },
            }) : undefined}
            {...rowSelectionProps}
          />
        </Spin>
      </Card>

      <Modal
        title={`${editingId ? 'Edit' : 'Create'} ${title}`}
        open={isModalVisible}
        onOk={handleSubmit}
        onCancel={() => setIsModalVisible(false)}
        confirmLoading={isLoading}
        width={800}
        destroyOnClose
        maskClosable={false}
      >
        <Form
          form={form}
          layout="vertical"
          initialValues={initialValues}
          preserve={false}
        >
          {formFields(form, !!editingId)}
        </Form>
      </Modal>
      
      <style jsx global>{`
        .ant-table-tbody > tr.ant-table-row-selected > td {
          background-color: #e6f7ff;
        }
        .ant-table-tbody > tr.ant-table-row:hover > td {
          background-color: #f5f5f5;
        }
      `}</style>
    </div>
  );
}

export default BaseCrud;
