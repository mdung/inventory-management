import React, { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { Table, Tag, Input, Select, message, Typography, Space, Button, Form } from 'antd';
import { SearchOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import type { TablePaginationConfig } from 'antd/es/table';
import type { FilterValue, SorterResult } from 'antd/es/table/interface';

import { Product } from '../../types/product';
import { getProducts, createProduct, updateProduct, deleteProduct } from '../../services/productService';

type ProductSearchParams = {
  page?: number;
  pageSize?: number;
  search?: string;
  status?: string;
  categoryId?: string;
  brandId?: string;
  sortField?: string;
  sortOrder?: string;
};

const { Text } = Typography;

type ProductStatus = 'ACTIVE' | 'INACTIVE' | 'DISCONTINUED';

const statusOptions: { value: ProductStatus; label: string; color: string }[] = [
  { value: 'ACTIVE', label: 'Active', color: 'green' },
  { value: 'INACTIVE', label: 'Inactive', color: 'red' },
  { value: 'DISCONTINUED', label: 'Discontinued', color: 'orange' },
];

interface Brand {
  id: string;
  name: string;
}

const brands: Brand[] = [
  { id: '1', name: 'Samsung' },
  { id: '2', name: 'Apple' },
  { id: '3', name: 'Nike' },
  { id: '4', name: 'Sony' },
];

const categories = [
  { id: '1', name: 'Electronics' },
  { id: '2', name: 'Clothing' },
  { id: '3', name: 'Books' },
  { id: '4', name: 'Home & Kitchen' },
];

const ProductList: React.FC = () => {
  const [loading, setLoading] = useState(false);
  const [products, setProducts] = useState<Product[]>([]);
  const [editingProduct, setEditingProduct] = useState<Product | null>(null);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [searchParams, setSearchParams] = useState<Partial<ProductSearchParams>>({});
  const [pagination, setPagination] = useState<TablePaginationConfig>({
    current: 1,
    pageSize: 10,
    total: 0,
  });
  
  const [form] = Form.useForm();
  const navigate = useNavigate();

  // Fetch products with current filters and pagination
  const fetchProducts = useCallback(async (params: Partial<ProductSearchParams> = {}) => {
    setLoading(true);
    try {
      const { current = 1, pageSize = 10, ...filters } = params;
      const response = await getProducts({
        page: current as number,
        pageSize: pageSize as number,
        ...filters,
      });
      
      setPagination(prev => ({
        ...prev,
        total: response.total,
        current: response.page,
        pageSize: response.pageSize,
      }));
      
      return {
        data: response.items,
        total: response.total,
      };
    } catch (error) {
      console.error('Error fetching products:', error);
      message.error('Failed to fetch products');
      return {
        data: [],
        total: 0,
      };
    } finally {
      setLoading(false);
    }
  }, []);

  // Handle table pagination and sorting
  const handleTableChange = (
    pagination: TablePaginationConfig,
    filters: Record<string, FilterValue | null>,
    sorter: SorterResult<Product> | SorterResult<Product>[]
  ) => {
    // Handle pagination
    if (pagination.current !== undefined) {
      setPagination(prev => ({
        ...prev,
        current: pagination.current,
        pageSize: pagination.pageSize || 10,
      }));
    }

    // Handle sorting
    if (sorter && !Array.isArray(sorter)) {
      const { field, order } = sorter;
      setSearchParams(prev => ({
        ...prev,
        sortField: field as string,
        sortOrder: order ? (order === 'ascend' ? 'asc' : 'desc') : undefined,
      }));
    }
    const sortField = sorter.field;
    const sortOrder = sorter.order;
    let sort = '';
    
    if (sortField && sortOrder) {
      sort = `${sortField},${sortOrder === 'ascend' ? 'asc' : 'desc'}`;
    }
    
    setSearchParams(prev => ({
      ...prev,
      sort,
    }));
    
    fetchProducts({
      ...pagination,
      sort,
    });
  };

  // Handle search
  const handleSearch = (values: Partial<ProductSearchParams>) => {
    const params: ProductSearchParams = {
      ...values,
      page: 1,
      pageSize: pagination.pageSize || 10,
    };
    setSearchParams(params);
    fetchProducts(params);
  };

  // Handle status filter change
  const handleStatusFilterChange = (value: string) => {
    setSearchParams(prev => ({
      ...prev,
      status: value,
    }));
  };

  // Handle category filter change
  const handleCategoryFilterChange = (value: string) => {
    setSearchParams(prev => ({
      ...prev,
      categoryId: value,
    }));
  };

  // Handle brand filter change
  const handleBrandFilterChange = (value: string) => {
    setSearchParams(prev => ({
      ...prev,
      brandId: value,
    }));
  };

  // Reset all filters
  const resetFilters = () => {
    setSearchParams({
      search: '',
      status: '',
      categoryId: '',
      brandId: '',
      sort: 'name,asc',
    });
  };

  // Handle create or update product
  const handleSubmit = async (values: any) => {
    try {
      setLoading(true);
      
      if (editingProduct) {
        await updateProduct(editingProduct.id, values as UpdateProductRequest);
        message.success('Product updated successfully');
      } else {
        await createProduct(values as CreateProductRequest);
        message.success('Product created successfully');
      }
      
      setIsModalVisible(false);
      fetchProducts();
    } catch (error) {
      console.error('Error saving product:', error);
      message.error('Failed to save product');
    } finally {
      setLoading(false);
    }
  };

  // Handle delete product
  const handleDelete = async (id: string) => {
    try {
      setLoading(true);
      await deleteProduct(id);
      message.success('Product deleted successfully');
      fetchProducts();
    } catch (error) {
      console.error('Error deleting product:', error);
      message.error('Failed to delete product');
    } finally {
      setLoading(false);
    }
  };

  // Handle status toggle
  const handleStatusToggle = async (id: string, currentStatus: string) => {
    try {
      setLoading(true);
      const newStatus = currentStatus === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE';
      await updateProductStatus(id, newStatus);
      message.success(`Product marked as ${newStatus.toLowerCase()}`);
      fetchProducts();
    } catch (error) {
      console.error('Error updating product status:', error);
      message.error('Failed to update product status');
    } finally {
      setLoading(false);
    }
  };

  // Handle view product details
  const handleViewDetails = (id: string) => {
    navigate(`/products/${id}`);
  };

  // Handle edit product
  const handleEdit = (product: Product) => {
    setEditingProduct(product);
    form.setFieldsValue({
      ...product,
      categoryId: product.categoryId,
      brandId: product.brandId,
    });
    setIsModalVisible(true);
  };

  // Handle create new product
  const handleCreate = () => {
    setEditingProduct(null);
    form.resetFields();
    setIsModalVisible(true);
  };

  // Load products on component mount and when search params change
  useEffect(() => {
    fetchProducts({
      current: 1,
      pageSize: 10,
    });
  }, [searchParams]);

  // Table columns
  const columns = [
    {
      title: 'Product',
      dataIndex: 'name',
      key: 'name',
      sorter: true,
      render: (_: any, record: Product) => (
        <div>
          <div style={{ fontWeight: 'bold' }}>{record.name}</div>
          <Text type="secondary">{record.sku}</Text>
        </div>
      ),
    },
    {
      title: 'Category',
      dataIndex: 'categoryName',
      key: 'category',
      sorter: true,
      render: (categoryName: string) => (
        <Tag color="blue">{categoryName || 'N/A'}</Tag>
      ),
    },
    {
      title: 'Brand',
      dataIndex: 'brandName',
      key: 'brand',
      sorter: true,
      render: (brandName: string) => brandName || 'N/A',
    },
    {
      title: 'Stock',
      key: 'stock',
      render: (_: any, record: Product) => (
        <div>
          <div>
            <Text strong>In Stock:</Text> {record.standardCost || 0} {record.unitOfMeasure}
          </div>
          <div>
            <Text type="secondary">Min: {record.minOrderQuantity || 0}</Text>
            {' | '}
            <Text type="secondary">Max: {record.maxOrderQuantity || '∞'}</Text>
          </div>
        </div>
      ),
    },
    {
      title: 'Price',
      key: 'price',
      sorter: (a: Product, b: Product) => (a.listPrice || 0) - (b.listPrice || 0),
      render: (_: any, record: Product) => (
        <div>
          <div><Text strong>${(record.listPrice || 0).toFixed(2)}</Text></div>
          <Text type="secondary" delete>${(record.standardCost || 0).toFixed(2)}</Text>
        </div>
      ),
    },
    {
      title: 'Status',
      dataIndex: 'status',
      key: 'status',
      filters: statusOptions.map(opt => ({ text: opt.label, value: opt.value })),
      render: (status: string) => {
        const statusOption = statusOptions.find(opt => opt.value === status);
        return (
          <Tag color={statusOption?.color || 'default'}>
            {statusOption?.label || status}
          </Tag>
        );
      },
    },
  ];

  // Fetch initial data
  useEffect(() => {
    const fetchData = async () => {
      setLoading(true);
      try {
        // In a real app, you would fetch categories and brands from your API
        // const categoriesData = await fetchCategories();
        // const brandsData = await fetchBrands();
        // setCategories(categoriesData);
        // setBrands(brandsData);
      } catch (error) {
        console.error('Error fetching data:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  // Handle form submission
  const handleSubmit = async (values: any) => {
    try {
      setLoading(true);
      if (editingProduct) {
        await updateProduct(editingProduct.id, values);
        message.success('Product updated successfully');
      } else {
        await createProduct(values);
        message.success('Product created successfully');
      }
      setIsModalVisible(false);
      fetchProducts(searchParams);
    } catch (error) {
      message.error('Error saving product');
      console.error('Error saving product:', error);
    } finally {
      setLoading(false);
    }
  };

  // Handle delete
  const handleDelete = async (id: string) => {
    try {
      setLoading(true);
      await deleteProduct(id);
      message.success('Product deleted successfully');
      fetchProducts(searchParams);
    } catch (error) {
      message.error('Error deleting product');
      console.error('Error deleting product:', error);
    } finally {
      setLoading(false);
    }
  };

  // Handle status toggle
  const handleStatusToggle = async (id: string, status: ProductStatus) => {
    try {
      setLoading(true);
      await updateProduct(id, { status });
      message.success('Status updated successfully');
      fetchProducts(searchParams);
    } catch (error) {
      message.error('Error updating status');
      console.error('Error updating status:', error);
    } finally {
      setLoading(false);
    }
  };

  // Handle view details
  const handleViewDetails = (id: string) => {
    navigate(`/products/${id}`);
  };

  // Handle edit
  const handleEdit = (product: Product) => {
    setEditingProduct(product);
    form.setFieldsValue(product);
    setIsModalVisible(true);
  };

  // Handle create new product
  const handleCreate = () => {
    setEditingProduct(null);
    form.resetFields();
    setIsModalVisible(true);
  };

  // Table columns
  const columns = [
    {
      title: 'Name',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: 'SKU',
      dataIndex: 'sku',
      key: 'sku',
    },
    {
      title: 'Status',
      dataIndex: 'status',
      key: 'status',
      render: (status: ProductStatus, record: Product) => (
        <Tag color={statusOptions.find(opt => opt.value === status)?.color}>
          {status}
        </Tag>
      ),
    },
    {
      title: 'Price',
      dataIndex: 'price',
      key: 'price',
      render: (price: number) => `$${price.toFixed(2)}`,
    },
    {
      title: 'Actions',
      key: 'actions',
      render: (_: any, record: Product) => (
        <Space size="middle">
          <Button
            type="link"
            icon={<EditOutlined />}
            onClick={() => handleEdit(record)}
          />
          <Button
            type="link"
            danger
            icon={<DeleteOutlined />}
            onClick={() => handleDelete(record.id)}
          />
        </Space>
      ),
    },
  ];

  // Search fields configuration
  const searchFields = [
    {
      name: 'search',
      label: 'Search',
      type: 'input',
      placeholder: 'Search by name or SKU',
      style: { width: 200 },
      prefix: <SearchOutlined />,
    },
    {
      name: 'status',
      label: 'Status',
      type: 'select',
      placeholder: 'Select status',
      options: statusOptions.map(option => ({
        value: option.value,
        label: option.label,
      })),
      style: { width: 150 },
      allowClear: true,
    }
    {
      key: 'search',
      label: 'Search',
      type: 'input',
      placeholder: 'Search by name, SKU, or barcode',
    },
    {
      key: 'status',
      label: 'Status',
      type: 'select',
      options: statusOptions.map(opt => ({ label: opt.label, value: opt.value })),
      placeholder: 'Select status',
    },
    {
      key: 'categoryId',
      label: 'Category',
      type: 'select',
      options: categories.map(cat => ({ label: cat.name, value: cat.id })),
      placeholder: 'Select category',
    },
    {
      key: 'brandId',
      label: 'Brand',
      type: 'select',
      options: brands.map(brand => ({ label: brand.name, value: brand.id })),
      placeholder: 'Select brand',
    },
  ];

  // Form fields for create/edit modal
  const formFields = (form: any, isEdit?: boolean) => (
    <>
      <Row gutter={16}>
        <Col span={12}>
          <Form.Item
            name="name"
            label="Product Name"
            rules={[{ required: true, message: 'Please enter product name' }]}
          >
            <Input placeholder="Enter product name" />
          </Form.Item>
        </Col>
        <Col span={12}>
          <Form.Item
            name="sku"
            label="SKU"
            rules={[{ required: true, message: 'Please enter SKU' }]}
          >
            <Input placeholder="Enter SKU" />
          </Form.Item>
        </Col>
      </Row>

      <Row gutter={16}>
        <Col span={12}>
          <Form.Item
            name="categoryId"
            label="Category"
            rules={[{ required: true, message: 'Please select a category' }]}
          >
            <Select placeholder="Select category" loading={loading}>
              {categories.map(category => (
                <Option key={category.id} value={category.id}>
                  {category.name}
                </Option>
              ))}
            </Select>
          </Form.Item>
        </Col>
        <Col span={12}>
          <Form.Item
            name="brandId"
            label="Brand"
            rules={[{ required: true, message: 'Please select a brand' }]}
          >
            <Select placeholder="Select brand" loading={loading}>
              {brands.map(brand => (
                <Option key={brand.id} value={brand.id}>
                  {brand.name}
                </Option>
              ))}
            </Select>
          </Form.Item>
        </Col>
      </Row>

      <Form.Item
        name="description"
        label="Description"
      >
        <Input.TextArea rows={3} placeholder="Enter product description" />
      </Form.Item>

      <Row gutter={16}>
        <Col span={8}>
          <Form.Item
            name="unitOfMeasure"
            label="Unit of Measure"
            initialValue="pcs"
            rules={[{ required: true }]}
          >
            <Select>
              <Option value="pcs">Pieces</Option>
              <Option value="kg">Kilograms</Option>
              <Option value="g">Grams</Option>
              <Option value="l">Liters</Option>
              <Option value="m">Meters</Option>
            </Select>
          </Form.Item>
        </Col>
        <Col span={8}>
          <Form.Item
            name="sellingPrice"
            label="Selling Price"
            rules={[{ required: true, message: 'Please enter selling price' }]}
          >
            <Input type="number" prefix="$" step="0.01" min="0" />
          </Form.Item>
        </Col>
        <Col span={8}>
          <Form.Item
            name="costPrice"
            label="Cost Price"
            rules={[{ required: true, message: 'Please enter cost price' }]}
          >
            <Input type="number" prefix="$" step="0.01" min="0" />
          </Form.Item>
        </Col>
      </Row>

      <Row gutter={16}>
        <Col span={8}>
          <Form.Item
            name="minStockLevel"
            label="Min Stock Level"
            initialValue={0}
          >
            <Input type="number" min="0" />
          </Form.Item>
        </Col>
        <Col span={8}>
          <Form.Item
            name="reorderPoint"
            label="Reorder Point"
            initialValue={0}
          >
            <Input type="number" min="0" />
          </Form.Item>
        </Col>
        <Col span={8}>
          <Form.Item
            name="maxStockLevel"
            label="Max Stock Level"
            initialValue={0}
          >
            <Input type="number" min="0" />
          </Form.Item>
        </Col>
      </Row>

      <Form.Item
        name="barcode"
        label="Barcode"
      >
        <Input placeholder="Enter barcode" />
      </Form.Item>

      <Form.Item
        name="isActive"
        label="Status"
        valuePropName="checked"
        initialValue={true}
      >
        <Checkbox>Active</Checkbox>
      </Form.Item>
    </>
  );

  return (
    <div className="product-list">
      <div style={{ marginBottom: 16 }}>
        <Input
          placeholder="Search products..."
          prefix={<SearchOutlined />}
          style={{ width: 200, marginRight: 8 }}
          value={searchParams.search}
          onChange={e => handleSearch(e.target.value)}
        />
        <Select
          placeholder="Filter by status"
          style={{ width: 150, marginRight: 8 }}
          allowClear
          onChange={handleStatusFilter}
          value={searchParams.status}
        >
          {statusOptions.map(option => (
            <Select.Option key={option.value} value={option.value}>
              {option.label}
            </Select.Option>
          ))}
        </Select>
        <Select
          placeholder="Filter by category"
          style={{ width: 150, marginRight: 8 }}
          allowClear
          onChange={handleCategoryFilter}
          value={searchParams.categoryId}
        >
          {categories.map(category => (
            <Select.Option key={category.id} value={category.id}>
              {category.name}
            </Select.Option>
          ))}
        </Select>
        <Select
          placeholder="Filter by brand"
          style={{ width: 150, marginRight: 8 }}
          allowClear
          onChange={handleBrandFilter}
          value={searchParams.brandId}
        >
          {brands.map(brand => (
            <Select.Option key={brand.id} value={brand.id}>
              {brand.name}
            </Select.Option>
          ))}
        </Select>
        <Button onClick={resetFilters} style={{ marginLeft: 8 }}>
          Reset Filters
        </Button>
      </div>
      <Table
        columns={columns}
        dataSource={products}
        rowKey="id"
        pagination={pagination}
        onChange={handleTableChange}
        loading={loading}
        scroll={{ x: true }}
      />
    </div>
  );
};

export default ProductList;
