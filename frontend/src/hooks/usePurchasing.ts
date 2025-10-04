import { useState, useCallback, useMemo } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { purchasingApi, PurchaseOrder, PurchaseOrderItem, PurchaseOrderSummary, PurchaseOrderSearchRequest } from '@/services/purchasingApi'

export interface PurchaseOrderFilters {
  search?: string
  supplierId?: string
  status?: string
  dateFrom?: string
  dateTo?: string
  poNumber?: string
}

export const usePurchasing = (initialFilters?: PurchaseOrderFilters) => {
  const queryClient = useQueryClient()
  const [searchTerm, setSearchTerm] = useState(initialFilters?.search || '')
  const [supplierFilter, setSupplierFilter] = useState(initialFilters?.supplierId || '')
  const [statusFilter, setStatusFilter] = useState(initialFilters?.status || '')
  const [dateFromFilter, setDateFromFilter] = useState(initialFilters?.dateFrom || '')
  const [dateToFilter, setDateToFilter] = useState(initialFilters?.dateTo || '')

  const currentFilters = useMemo(() => ({
    search: searchTerm,
    supplierId: supplierFilter,
    status: statusFilter,
    dateFrom: dateFromFilter,
    dateTo: dateToFilter,
  }), [searchTerm, supplierFilter, statusFilter, dateFromFilter, dateToFilter])

  // Query for purchase orders
  const {
    data: purchaseOrders = [],
    isLoading: purchaseOrdersLoading,
    error: purchaseOrdersError,
    refetch: refetchPurchaseOrders
  } = useQuery({
    queryKey: ['purchase-orders', currentFilters],
    queryFn: () => purchasingApi.getPurchaseOrders(currentFilters),
    staleTime: 2 * 60 * 1000, // 2 minutes
    gcTime: 5 * 60 * 1000, // 5 minutes
  })

  // Query for purchase order summary
  const {
    data: purchaseOrderSummary,
    isLoading: summaryLoading,
    error: summaryError,
    refetch: refetchSummary
  } = useQuery({
    queryKey: ['purchase-order-summary'],
    queryFn: () => purchasingApi.getPurchaseOrderSummary(),
    staleTime: 1 * 60 * 1000, // 1 minute
    gcTime: 2 * 60 * 1000, // 2 minutes
  })

  // Filtered purchase orders based on search term
  const filteredPurchaseOrders = useMemo(() => {
    let filtered = purchaseOrders

    if (searchTerm) {
      filtered = filtered.filter(po =>
        po.poNumber.toLowerCase().includes(searchTerm.toLowerCase()) ||
        po.supplierName.toLowerCase().includes(searchTerm.toLowerCase()) ||
        po.buyerName.toLowerCase().includes(searchTerm.toLowerCase())
      )
    }

    return filtered
  }, [purchaseOrders, searchTerm])

  // Create purchase order mutation
  const createPurchaseOrderMutation = useMutation({
    mutationFn: purchasingApi.createPurchaseOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['purchase-orders'] })
      queryClient.invalidateQueries({ queryKey: ['purchase-order-summary'] })
    },
  })

  // Update purchase order mutation
  const updatePurchaseOrderMutation = useMutation({
    mutationFn: ({ id, data }: { id: string; data: any }) => purchasingApi.updatePurchaseOrder(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['purchase-orders'] })
      queryClient.invalidateQueries({ queryKey: ['purchase-order-summary'] })
    },
  })

  // Delete purchase order mutation
  const deletePurchaseOrderMutation = useMutation({
    mutationFn: purchasingApi.deletePurchaseOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['purchase-orders'] })
      queryClient.invalidateQueries({ queryKey: ['purchase-order-summary'] })
    },
  })

  // Update status mutation
  const updateStatusMutation = useMutation({
    mutationFn: ({ id, status }: { id: string; status: string }) => purchasingApi.updatePurchaseOrderStatus(id, status),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['purchase-orders'] })
      queryClient.invalidateQueries({ queryKey: ['purchase-order-summary'] })
    },
  })

  // Receive purchase order mutation
  const receivePurchaseOrderMutation = useMutation({
    mutationFn: ({ id, data }: { id: string; data: any }) => purchasingApi.receivePurchaseOrder(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['purchase-orders'] })
      queryClient.invalidateQueries({ queryKey: ['purchase-order-summary'] })
    },
  })

  // Actions
  const createPurchaseOrder = useCallback(async (data: any) => {
    try {
      const result = await createPurchaseOrderMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [createPurchaseOrderMutation])

  const updatePurchaseOrder = useCallback(async (id: string, data: any) => {
    try {
      const result = await updatePurchaseOrderMutation.mutateAsync({ id, data })
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updatePurchaseOrderMutation])

  const deletePurchaseOrder = useCallback(async (id: string) => {
    try {
      await deletePurchaseOrderMutation.mutateAsync(id)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [deletePurchaseOrderMutation])

  const updatePurchaseOrderStatus = useCallback(async (id: string, status: string) => {
    try {
      await updateStatusMutation.mutateAsync({ id, status })
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateStatusMutation])

  const receivePurchaseOrder = useCallback(async (id: string, data: any) => {
    try {
      await receivePurchaseOrderMutation.mutateAsync({ id, data })
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [receivePurchaseOrderMutation])

  const clearFilters = useCallback(() => {
    setSearchTerm('')
    setSupplierFilter('')
    setStatusFilter('')
    setDateFromFilter('')
    setDateToFilter('')
  }, [])

  // Get unique suppliers for filter dropdown
  const suppliers = useMemo(() => {
    return [...new Set(purchaseOrders.map(po => po.supplierName))]
  }, [purchaseOrders])

  // Get unique statuses for filter dropdown
  const statuses = useMemo(() => {
    return [...new Set(purchaseOrders.map(po => po.status))]
  }, [purchaseOrders])

  return {
    // Data
    purchaseOrders: filteredPurchaseOrders,
    purchaseOrderSummary,
    
    // Loading states
    isLoading: purchaseOrdersLoading || summaryLoading,
    purchaseOrdersLoading,
    summaryLoading,
    
    // Error states
    error: purchaseOrdersError || summaryError,
    purchaseOrdersError,
    summaryError,
    
    // Filters
    searchTerm, setSearchTerm,
    supplierFilter, setSupplierFilter,
    statusFilter, setStatusFilter,
    dateFromFilter, setDateFromFilter,
    dateToFilter, setDateToFilter,
    clearFilters,
    
    // Filter options
    suppliers,
    statuses,
    
    // Actions
    createPurchaseOrder,
    updatePurchaseOrder,
    deletePurchaseOrder,
    updatePurchaseOrderStatus,
    receivePurchaseOrder,
    
    // Refetch functions
    refetchPurchaseOrders,
    refetchSummary,
    
    // Mutation states
    isCreating: createPurchaseOrderMutation.isPending,
    isUpdating: updatePurchaseOrderMutation.isPending,
    isDeleting: deletePurchaseOrderMutation.isPending,
    isUpdatingStatus: updateStatusMutation.isPending,
    isReceiving: receivePurchaseOrderMutation.isPending,
    
    // Mutation errors
    createError: createPurchaseOrderMutation.error,
    updateError: updatePurchaseOrderMutation.error,
    deleteError: deletePurchaseOrderMutation.error,
    updateStatusError: updateStatusMutation.error,
    receiveError: receivePurchaseOrderMutation.error,
  }
}

// Individual purchase order hook
export const usePurchaseOrder = (id: string) => {
  const queryClient = useQueryClient()

  const {
    data: purchaseOrder,
    isLoading,
    error,
    refetch
  } = useQuery({
    queryKey: ['purchase-order', id],
    queryFn: () => purchasingApi.getPurchaseOrderById(id),
    enabled: !!id,
    staleTime: 5 * 60 * 1000, // 5 minutes
  })

  const updatePurchaseOrderMutation = useMutation({
    mutationFn: (data: any) => purchasingApi.updatePurchaseOrder(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['purchase-order', id] })
      queryClient.invalidateQueries({ queryKey: ['purchase-orders'] })
    },
  })

  const updatePurchaseOrder = useCallback(async (data: any) => {
    try {
      const result = await updatePurchaseOrderMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updatePurchaseOrderMutation])

  return {
    purchaseOrder,
    isLoading,
    error,
    updatePurchaseOrder,
    refetch,
    isUpdating: updatePurchaseOrderMutation.isPending,
    updateError: updatePurchaseOrderMutation.error,
  }
}