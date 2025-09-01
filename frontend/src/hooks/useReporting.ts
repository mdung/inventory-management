import { useState, useCallback, useMemo } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'

// Types
export interface KPI {
  id: string
  name: string
  value: number
  unit: string
  change: number
  changePercent: number
  trend: 'up' | 'down' | 'stable'
  target: number
  status: 'good' | 'warning' | 'critical'
  category: 'INVENTORY' | 'SALES' | 'PURCHASING' | 'OPERATIONS' | 'FINANCIAL'
  period: string
  lastUpdated: string
}

export interface ChartData {
  id: string
  name: string
  type: 'LINE' | 'BAR' | 'PIE' | 'AREA' | 'SCATTER'
  data: any[]
  config: {
    xAxis: string
    yAxis: string
    series: string[]
    colors?: string[]
  }
  period: string
  lastUpdated: string
}

export interface Report {
  id: string
  name: string
  description?: string
  type: 'INVENTORY' | 'SALES' | 'PURCHASING' | 'OPERATIONS' | 'FINANCIAL' | 'CUSTOM'
  status: 'DRAFT' | 'SCHEDULED' | 'RUNNING' | 'COMPLETED' | 'FAILED'
  format: 'PDF' | 'EXCEL' | 'CSV' | 'JSON'
  schedule?: 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'QUARTERLY' | 'YEARLY'
  lastRun?: string
  nextRun?: string
  size?: string
  downloadUrl?: string
  parameters: ReportParameter[]
  createdAt: string
  updatedAt: string
}

export interface ReportParameter {
  id: string
  name: string
  type: 'STRING' | 'NUMBER' | 'DATE' | 'BOOLEAN' | 'SELECT'
  required: boolean
  defaultValue?: any
  options?: string[]
  description?: string
}

export interface ReportFilter {
  search?: string
  type?: string
  status?: string
  format?: string
  schedule?: string
  dateFrom?: string
  dateTo?: string
}

export interface CreateReportRequest {
  name: string
  description?: string
  type: string
  format: string
  schedule?: string
  parameters: {
    name: string
    type: string
    required: boolean
    defaultValue?: any
    options?: string[]
    description?: string
  }[]
}

export interface UpdateReportRequest extends Partial<CreateReportRequest> {
  id: string
}

export interface RunReportRequest {
  reportId: string
  parameters: Record<string, any>
  format: string
}

export interface ExportRequest {
  reportType: string
  format: string
  filters: Record<string, any>
  parameters?: Record<string, any>
}

export interface Dashboard {
  id: string
  name: string
  description?: string
  layout: DashboardLayout
  widgets: DashboardWidget[]
  isDefault: boolean
  createdAt: string
  updatedAt: string
}

export interface DashboardLayout {
  columns: number
  rows: number
  grid: DashboardGridItem[]
}

export interface DashboardGridItem {
  id: string
  widgetId: string
  x: number
  y: number
  width: number
  height: number
}

export interface DashboardWidget {
  id: string
  name: string
  type: 'KPI' | 'CHART' | 'TABLE' | 'METRIC' | 'ALERT'
  config: any
  dataSource: string
  refreshInterval?: number
}

// Mock API functions - replace with actual API calls
const reportingApi = {
  getKPIs: async (): Promise<KPI[]> => {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    return [
      {
        id: '1',
        name: 'Inventory Turnover',
        value: 4.2,
        unit: 'x',
        change: 0.3,
        changePercent: 7.7,
        trend: 'up',
        target: 4.0,
        status: 'good',
        category: 'INVENTORY',
        period: 'Last 30 days',
        lastUpdated: '2024-01-15T10:00:00Z'
      },
      {
        id: '2',
        name: 'Stock Accuracy',
        value: 98.7,
        unit: '%',
        change: -0.3,
        changePercent: -0.3,
        trend: 'down',
        target: 99.0,
        status: 'warning',
        category: 'INVENTORY',
        period: 'Last 30 days',
        lastUpdated: '2024-01-15T10:00:00Z'
      },
      {
        id: '3',
        name: 'Order Fill Rate',
        value: 96.2,
        unit: '%',
        change: 2.1,
        changePercent: 2.2,
        trend: 'up',
        target: 95.0,
        status: 'good',
        category: 'SALES',
        period: 'Last 30 days',
        lastUpdated: '2024-01-15T10:00:00Z'
      },
      {
        id: '4',
        name: 'Days Sales Outstanding',
        value: 28.5,
        unit: 'days',
        change: -3.2,
        changePercent: -10.1,
        trend: 'down',
        target: 30.0,
        status: 'good',
        category: 'FINANCIAL',
        period: 'Last 30 days',
        lastUpdated: '2024-01-15T10:00:00Z'
      },
      {
        id: '5',
        name: 'Supplier Lead Time',
        value: 12.3,
        unit: 'days',
        change: 1.2,
        changePercent: 10.8,
        trend: 'up',
        target: 10.0,
        status: 'warning',
        category: 'PURCHASING',
        period: 'Last 30 days',
        lastUpdated: '2024-01-15T10:00:00Z'
      },
      {
        id: '6',
        name: 'Warehouse Utilization',
        value: 78.4,
        unit: '%',
        change: 2.1,
        changePercent: 2.8,
        trend: 'up',
        target: 80.0,
        status: 'good',
        category: 'OPERATIONS',
        period: 'Last 30 days',
        lastUpdated: '2024-01-15T10:00:00Z'
      }
    ]
  },
  
  getChartData: async (): Promise<ChartData[]> => {
    await new Promise(resolve => setTimeout(resolve, 400))
    
    return [
      {
        id: '1',
        name: 'Inventory Value Trend',
        type: 'LINE',
        data: [
          { month: 'Jan', value: 125000, target: 120000 },
          { month: 'Feb', value: 132000, target: 125000 },
          { month: 'Mar', value: 128000, target: 130000 },
          { month: 'Apr', value: 135000, target: 135000 },
          { month: 'May', value: 142000, target: 140000 },
          { month: 'Jun', value: 138000, target: 145000 }
        ],
        config: {
          xAxis: 'month',
          yAxis: 'value',
          series: ['value', 'target'],
          colors: ['#3B82F6', '#EF4444']
        },
        period: 'Last 6 months',
        lastUpdated: '2024-01-15T10:00:00Z'
      },
      {
        id: '2',
        name: 'Sales by Category',
        type: 'PIE',
        data: [
          { category: 'Electronics', value: 45, percentage: 45 },
          { category: 'Accessories', value: 25, percentage: 25 },
          { category: 'Software', value: 20, percentage: 20 },
          { category: 'Services', value: 10, percentage: 10 }
        ],
        config: {
          xAxis: 'category',
          yAxis: 'value',
          series: ['value'],
          colors: ['#3B82F6', '#10B981', '#F59E0B', '#EF4444']
        },
        period: 'Last 30 days',
        lastUpdated: '2024-01-15T10:00:00Z'
      },
      {
        id: '3',
        name: 'Stock Movement by Type',
        type: 'BAR',
        data: [
          { type: 'Receipts', quantity: 1250, value: 45000 },
          { type: 'Issues', quantity: 980, value: 32000 },
          { type: 'Transfers', quantity: 320, value: 12000 },
          { type: 'Adjustments', quantity: 45, value: 1800 }
        ],
        config: {
          xAxis: 'type',
          yAxis: 'quantity',
          series: ['quantity', 'value'],
          colors: ['#3B82F6', '#10B981']
        },
        period: 'Last 30 days',
        lastUpdated: '2024-01-15T10:00:00Z'
      }
    ]
  },
  
  getReports: async (filters?: ReportFilter): Promise<Report[]> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const mockReports: Report[] = [
      {
        id: '1',
        name: 'Monthly Inventory Report',
        description: 'Comprehensive inventory status and valuation report',
        type: 'INVENTORY',
        status: 'COMPLETED',
        format: 'PDF',
        schedule: 'MONTHLY',
        lastRun: '2024-01-01T09:00:00Z',
        nextRun: '2024-02-01T09:00:00Z',
        size: '2.4 MB',
        downloadUrl: '/reports/inventory-monthly-2024-01.pdf',
        parameters: [
          {
            id: '1',
            name: 'Warehouse',
            type: 'SELECT',
            required: false,
            options: ['All', 'Main DC', 'East FC'],
            description: 'Select specific warehouse or all'
          },
          {
            id: '2',
            name: 'Include Zero Stock',
            type: 'BOOLEAN',
            required: false,
            defaultValue: false,
            description: 'Include items with zero stock'
          }
        ],
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-01T09:00:00Z'
      },
      {
        id: '2',
        name: 'Sales Performance Analysis',
        description: 'Detailed sales analysis with trends and insights',
        type: 'SALES',
        status: 'COMPLETED',
        format: 'EXCEL',
        schedule: 'WEEKLY',
        lastRun: '2024-01-14T18:00:00Z',
        nextRun: '2024-01-21T18:00:00Z',
        size: '1.8 MB',
        downloadUrl: '/reports/sales-weekly-2024-W02.xlsx',
        parameters: [
          {
            id: '3',
            name: 'Date Range',
            type: 'DATE',
            required: true,
            description: 'Select date range for analysis'
          },
          {
            id: '4',
            name: 'Customer Group',
            type: 'SELECT',
            required: false,
            options: ['All', 'Enterprise', 'SMB', 'Retail'],
            description: 'Filter by customer group'
          }
        ],
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-14T18:00:00Z'
      },
      {
        id: '3',
        name: 'Supplier Performance Report',
        description: 'Supplier evaluation and performance metrics',
        type: 'PURCHASING',
        status: 'RUNNING',
        format: 'CSV',
        schedule: 'MONTHLY',
        lastRun: '2024-01-13T12:00:00Z',
        nextRun: '2024-01-20T12:00:00Z',
        size: '0.9 MB',
        downloadUrl: '/reports/supplier-performance-2024-01.csv',
        parameters: [
          {
            id: '5',
            name: 'Performance Threshold',
            type: 'NUMBER',
            required: false,
            defaultValue: 80,
            description: 'Minimum performance score to include'
          }
        ],
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-13T12:00:00Z'
      }
    ]
    
    let filtered = mockReports
    
    if (filters?.search) {
      const searchLower = filters.search.toLowerCase()
      filtered = filtered.filter(report => 
        report.name.toLowerCase().includes(searchLower) ||
        report.description?.toLowerCase().includes(searchLower)
      )
    }
    
    if (filters?.type) {
      filtered = filtered.filter(report => report.type === filters.type)
    }
    
    if (filters?.status) {
      filtered = filtered.filter(report => report.status === filters.status)
    }
    
    if (filters?.format) {
      filtered = filtered.filter(report => report.format === filters.format)
    }
    
    if (filters?.schedule) {
      filtered = filtered.filter(report => report.schedule === filters.schedule)
    }
    
    return filtered
  },
  
  getDashboards: async (): Promise<Dashboard[]> => {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    return [
      {
        id: '1',
        name: 'Executive Dashboard',
        description: 'High-level KPIs and metrics for executives',
        layout: {
          columns: 4,
          rows: 3,
          grid: [
            { id: '1', widgetId: 'kpi-1', x: 0, y: 0, width: 2, height: 1 },
            { id: '2', widgetId: 'kpi-2', x: 2, y: 0, width: 2, height: 1 },
            { id: '3', widgetId: 'chart-1', x: 0, y: 1, width: 4, height: 2 }
          ]
        },
        widgets: [
          {
            id: 'kpi-1',
            name: 'Inventory Turnover',
            type: 'KPI',
            config: { metric: 'inventory-turnover' },
            dataSource: 'kpi-service',
            refreshInterval: 300000
          },
          {
            id: 'kpi-2',
            name: 'Order Fill Rate',
            type: 'KPI',
            config: { metric: 'order-fill-rate' },
            dataSource: 'kpi-service',
            refreshInterval: 300000
          },
          {
            id: 'chart-1',
            name: 'Inventory Value Trend',
            type: 'CHART',
            config: { chartType: 'line', metric: 'inventory-value' },
            dataSource: 'chart-service',
            refreshInterval: 600000
          }
        ],
        isDefault: true,
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-15T10:00:00Z'
      }
    ]
  },
  
  createReport: async (data: CreateReportRequest): Promise<Report> => {
    await new Promise(resolve => setTimeout(resolve, 800))
    
    const newReport: Report = {
      id: Math.random().toString(36).substr(2, 9),
      name: data.name,
      description: data.description,
      type: data.type as any,
      status: 'DRAFT',
      format: data.format as any,
      schedule: data.schedule as any,
      parameters: data.parameters.map((param, index) => ({
        id: (index + 1).toString(),
        name: param.name,
        type: param.type as any,
        required: param.required,
        defaultValue: param.defaultValue,
        options: param.options,
        description: param.description
      })),
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
    
    return newReport
  },
  
  updateReport: async (data: UpdateReportRequest): Promise<Report> => {
    await new Promise(resolve => setTimeout(resolve, 600))
    
    const updatedReport: Report = {
      id: data.id,
      name: data.name || 'Report Name',
      description: data.description,
      type: data.type as any || 'INVENTORY',
      status: 'DRAFT',
      format: data.format as any || 'PDF',
      schedule: data.schedule as any,
      parameters: data.parameters ? data.parameters.map((param, index) => ({
        id: (index + 1).toString(),
        name: param.name,
        type: param.type as any || 'STRING',
        required: param.required || false,
        defaultValue: param.defaultValue,
        options: param.options,
        description: param.description
      })) : [],
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: new Date().toISOString()
    }
    
    return updatedReport
  },
  
  deleteReport: async (id: string): Promise<void> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    console.log(`Deleting report with ID: ${id}`)
  },
  
  runReport: async (data: RunReportRequest): Promise<{ downloadUrl: string; size: string }> => {
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    return {
      downloadUrl: `/reports/generated-${Date.now()}.${data.format.toLowerCase()}`,
      size: '1.5 MB'
    }
  },
  
  exportData: async (data: ExportRequest): Promise<{ downloadUrl: string; size: string }> => {
    await new Promise(resolve => setTimeout(resolve, 800))
    
    return {
      downloadUrl: `/exports/${data.reportType}-${Date.now()}.${data.format.toLowerCase()}`,
      size: '2.1 MB'
    }
  },
  
  getReportTypes: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 100))
    return ['INVENTORY', 'SALES', 'PURCHASING', 'OPERATIONS', 'FINANCIAL', 'CUSTOM']
  },
  
  getReportFormats: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 100))
    return ['PDF', 'EXCEL', 'CSV', 'JSON']
  },
  
  getReportSchedules: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 100))
    return ['DAILY', 'WEEKLY', 'MONTHLY', 'QUARTERLY', 'YEARLY']
  },
  
  getParameterTypes: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 100))
    return ['STRING', 'NUMBER', 'DATE', 'BOOLEAN', 'SELECT']
  }
}

// Hook
export const useReporting = (filters?: ReportFilter) => {
  const queryClient = useQueryClient()
  const [searchTerm, setSearchTerm] = useState('')
  const [typeFilter, setTypeFilter] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [formatFilter, setFormatFilter] = useState('')
  const [scheduleFilter, setScheduleFilter] = useState('')

  // Query for KPIs
  const {
    data: kpis = [],
    isLoading: kpisLoading,
    error: kpisError,
    refetch: refetchKPIs
  } = useQuery({
    queryKey: ['kpis'],
    queryFn: () => reportingApi.getKPIs(),
    staleTime: 5 * 60 * 1000, // 5 minutes
    gcTime: 10 * 60 * 1000, // 10 minutes
  })

  // Query for chart data
  const {
    data: chartData = [],
    isLoading: chartDataLoading,
    error: chartDataError,
    refetch: refetchChartData
  } = useQuery({
    queryKey: ['chart-data'],
    queryFn: () => reportingApi.getChartData(),
    staleTime: 5 * 60 * 1000, // 5 minutes
    gcTime: 10 * 60 * 1000, // 10 minutes
  })

  // Query for reports
  const {
    data: reports = [],
    isLoading: reportsLoading,
    error: reportsError,
    refetch: refetchReports
  } = useQuery({
    queryKey: ['reports', filters],
    queryFn: () => reportingApi.getReports(filters),
    staleTime: 2 * 60 * 1000, // 2 minutes
    gcTime: 5 * 60 * 1000, // 5 minutes
  })

  // Query for dashboards
  const {
    data: dashboards = [],
    isLoading: dashboardsLoading,
    error: dashboardsError,
    refetch: refetchDashboards
  } = useQuery({
    queryKey: ['dashboards'],
    queryFn: () => reportingApi.getDashboards(),
    staleTime: 10 * 60 * 1000, // 10 minutes
    gcTime: 20 * 60 * 1000, // 20 minutes
  })

  // Query for reference data
  const { data: reportTypes = [] } = useQuery({
    queryKey: ['report-types'],
    queryFn: () => reportingApi.getReportTypes(),
    staleTime: 60 * 60 * 1000, // 1 hour
  })

  const { data: reportFormats = [] } = useQuery({
    queryKey: ['report-formats'],
    queryFn: () => reportingApi.getReportFormats(),
    staleTime: 60 * 60 * 1000, // 1 hour
  })

  const { data: reportSchedules = [] } = useQuery({
    queryKey: ['report-schedules'],
    queryFn: () => reportingApi.getReportSchedules(),
    staleTime: 60 * 60 * 1000, // 1 hour
  })

  const { data: parameterTypes = [] } = useQuery({
    queryKey: ['parameter-types'],
    queryFn: () => reportingApi.getParameterTypes(),
    staleTime: 60 * 60 * 1000, // 1 hour
  })

  // Create report mutation
  const createReportMutation = useMutation({
    mutationFn: reportingApi.createReport,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['reports'] })
    },
  })

  // Update report mutation
  const updateReportMutation = useMutation({
    mutationFn: reportingApi.updateReport,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['reports'] })
    },
  })

  // Delete report mutation
  const deleteReportMutation = useMutation({
    mutationFn: reportingApi.deleteReport,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['reports'] })
    },
  })

  // Run report mutation
  const runReportMutation = useMutation({
    mutationFn: reportingApi.runReport,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['reports'] })
    },
  })

  // Export data mutation
  const exportDataMutation = useMutation({
    mutationFn: reportingApi.exportData,
  })

  // Filtered reports
  const filteredReports = useMemo(() => {
    let filtered = reports

    if (searchTerm) {
      const searchLower = searchTerm.toLowerCase()
      filtered = filtered.filter(report => 
        report.name.toLowerCase().includes(searchLower) ||
        report.description?.toLowerCase().includes(searchLower)
      )
    }

    if (typeFilter) {
      filtered = filtered.filter(report => report.type === typeFilter)
    }

    if (statusFilter) {
      filtered = filtered.filter(report => report.status === statusFilter)
    }

    if (formatFilter) {
      filtered = filtered.filter(report => report.format === formatFilter)
    }

    if (scheduleFilter) {
      filtered = filtered.filter(report => report.schedule === scheduleFilter)
    }

    return filtered
  }, [reports, searchTerm, typeFilter, statusFilter, formatFilter, scheduleFilter])

  // Actions
  const createReport = useCallback(async (data: CreateReportRequest) => {
    try {
      const result = await createReportMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [createReportMutation])

  const updateReport = useCallback(async (data: UpdateReportRequest) => {
    try {
      const result = await updateReportMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateReportMutation])

  const deleteReport = useCallback(async (id: string) => {
    try {
      await deleteReportMutation.mutateAsync(id)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [deleteReportMutation])

  const runReport = useCallback(async (data: RunReportRequest) => {
    try {
      const result = await runReportMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [runReportMutation])

  const exportData = useCallback(async (data: ExportRequest) => {
    try {
      const result = await exportDataMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [exportDataMutation])

  const clearFilters = useCallback(() => {
    setSearchTerm('')
    setTypeFilter('')
    setStatusFilter('')
    setFormatFilter('')
    setScheduleFilter('')
  }, [])

  const refetchAll = useCallback(() => {
    refetchKPIs()
    refetchChartData()
    refetchReports()
    refetchDashboards()
  }, [refetchKPIs, refetchChartData, refetchReports, refetchDashboards])

  return {
    // Data
    kpis,
    chartData,
    reports: filteredReports,
    dashboards,
    reportTypes,
    reportFormats,
    reportSchedules,
    parameterTypes,
    
    // Loading states
    isLoading: kpisLoading || chartDataLoading || reportsLoading || dashboardsLoading,
    kpisLoading,
    chartDataLoading,
    reportsLoading,
    dashboardsLoading,
    
    // Errors
    error: kpisError || chartDataError || reportsError || dashboardsError,
    kpisError,
    chartDataError,
    reportsError,
    dashboardsError,
    
    // Filters
    searchTerm,
    setSearchTerm,
    typeFilter,
    setTypeFilter,
    statusFilter,
    setStatusFilter,
    formatFilter,
    setFormatFilter,
    scheduleFilter,
    setScheduleFilter,
    clearFilters,
    
    // Actions
    createReport,
    updateReport,
    deleteReport,
    runReport,
    exportData,
    refetchAll,
    
    // Mutation states
    isCreatingReport: createReportMutation.isPending,
    isUpdatingReport: updateReportMutation.isPending,
    isDeletingReport: deleteReportMutation.isPending,
    isRunningReport: runReportMutation.isPending,
    isExportingData: exportDataMutation.isPending,
    
    // Mutation errors
    createReportError: createReportMutation.error,
    updateReportError: updateReportMutation.error,
    deleteReportError: deleteReportMutation.error,
    runReportError: runReportMutation.error,
    exportDataError: exportDataMutation.error,
  }
}

// Individual report hook
export const useReport = (id: string) => {
  const queryClient = useQueryClient()

  const {
    data: report,
    isLoading,
    error,
    refetch
  } = useQuery({
    queryKey: ['report', id],
    queryFn: () => {
      // Find the report from the reports list
      const reports = queryClient.getQueryData(['reports']) as Report[]
      return reports?.find(r => r.id === id)
    },
    enabled: !!id,
    staleTime: 2 * 60 * 1000, // 2 minutes
  })

  const updateReportMutation = useMutation({
    mutationFn: reportingApi.updateReport,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['report', id] })
      queryClient.invalidateQueries({ queryKey: ['reports'] })
    },
  })

  const updateReport = useCallback(async (data: UpdateReportRequest) => {
    try {
      const result = await updateReportMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateReportMutation])

  return {
    report,
    isLoading,
    error,
    updateReport,
    refetch,
    isUpdating: updateReportMutation.isPending,
    updateError: updateReportMutation.error,
  }
}


