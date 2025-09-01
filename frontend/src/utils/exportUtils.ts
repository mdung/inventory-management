import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'
import jsPDF from 'jspdf'
import 'jspdf-autotable'
import { ExportConfig } from '@/components/export/DataExportManager'

// Mock data generator for demonstration
const generateMockData = (dataType: string, columns: string[], rowCount: number = 10) => {
  const mockData: Record<string, any>[] = []
  
  for (let i = 0; i < rowCount; i++) {
    const row: Record<string, any> = {}
    
    columns.forEach(column => {
      switch (column) {
        case 'id':
          row[column] = `ID-${String(i + 1).padStart(3, '0')}`
          break
        case 'sku':
          row[column] = `SKU-${String(i + 1).padStart(6, '0')}`
          break
        case 'name':
          row[column] = `Product ${i + 1}`
          break
        case 'category':
          row[column] = ['Electronics', 'Clothing', 'Books', 'Home'][i % 4]
          break
        case 'price':
          row[column] = Math.round((Math.random() * 1000 + 10) * 100) / 100
          break
        case 'cost':
          row[column] = Math.round((Math.random() * 800 + 5) * 100) / 100
          break
        case 'stockLevel':
          row[column] = Math.floor(Math.random() * 1000)
          break
        case 'supplier':
          row[column] = `Supplier ${i % 5 + 1}`
          break
        case 'status':
          row[column] = ['Active', 'Inactive', 'Pending'][i % 3]
          break
        case 'warehouseName':
          row[column] = `Warehouse ${i % 3 + 1}`
          break
        case 'locationName':
          row[column] = `Location ${String.fromCharCode(65 + (i % 26))}${i + 1}`
          break
        case 'quantity':
          row[column] = Math.floor(Math.random() * 500)
          break
        case 'availableQuantity':
          row[column] = Math.floor(Math.random() * 400)
          break
        case 'reservedQuantity':
          row[column] = Math.floor(Math.random() * 100)
          break
        case 'lastMovementDate':
          row[column] = new Date(Date.now() - Math.random() * 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
          break
        case 'orderNumber':
          row[column] = `ORD-${String(i + 1).padStart(6, '0')}`
          break
        case 'customerName':
          row[column] = `Customer ${i + 1}`
          break
        case 'orderDate':
          row[column] = new Date(Date.now() - Math.random() * 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
          break
        case 'totalAmount':
          row[column] = Math.round((Math.random() * 5000 + 100) * 100) / 100
          break
        case 'email':
          row[column] = `customer${i + 1}@example.com`
          break
        case 'phone':
          row[column] = `+1-555-${String(Math.floor(Math.random() * 900 + 100))}-${String(Math.floor(Math.random() * 9000 + 1000))}`
          break
        case 'address':
          row[column] = `${Math.floor(Math.random() * 9999) + 1} Main St, City ${i + 1}`
          break
        case 'totalOrders':
          row[column] = Math.floor(Math.random() * 50)
          break
        case 'totalProducts':
          row[column] = Math.floor(Math.random() * 200)
          break
        default:
          row[column] = `Value ${i + 1}`
      }
    })
    
    mockData.push(row)
  }
  
  return mockData
}

// Export to Excel
export const exportToExcel = async (config: ExportConfig): Promise<string> => {
  try {
    const data = generateMockData(config.dataType, config.columns, 50)
    
    // Create workbook and worksheet
    const workbook = XLSX.utils.book_new()
    const worksheet = XLSX.utils.json_to_sheet(data)
    
    // Auto-size columns
    const columnWidths = config.columns.map(col => ({
      wch: Math.max(
        col.length,
        ...data.map(row => String(row[col]).length)
      )
    }))
    worksheet['!cols'] = columnWidths
    
    // Add worksheet to workbook
    XLSX.utils.book_append_sheet(workbook, worksheet, config.dataType.charAt(0).toUpperCase() + config.dataType.slice(1))
    
    // Generate file
    const excelBuffer = XLSX.write(workbook, { bookType: 'xlsx', type: 'array' })
    const blob = new Blob([excelBuffer], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    
    // Save file
    const fileName = `${config.fileName}.xlsx`
    saveAs(blob, fileName)
    
    return fileName
  } catch (error) {
    console.error('Excel export failed:', error)
    throw new Error('Failed to export to Excel')
  }
}

// Export to CSV
export const exportToCSV = async (config: ExportConfig): Promise<string> => {
  try {
    const data = generateMockData(config.dataType, config.columns, 50)
    
    // Convert to CSV format
    let csvContent = ''
    
    // Add headers if requested
    if (config.includeHeaders) {
      csvContent += config.columns.map(col => `"${col}"`).join(',') + '\n'
    }
    
    // Add data rows
    data.forEach(row => {
      const rowValues = config.columns.map(col => {
        const value = row[col]
        // Escape quotes and wrap in quotes if contains comma or newline
        const escapedValue = String(value).replace(/"/g, '""')
        return `"${escapedValue}"`
      })
      csvContent += rowValues.join(',') + '\n'
    })
    
    // Create blob and save
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' })
    const fileName = `${config.fileName}.csv`
    saveAs(blob, fileName)
    
    return fileName
  } catch (error) {
    console.error('CSV export failed:', error)
    throw new Error('Failed to export to CSV')
  }
}

// Export to PDF
export const exportToPDF = async (config: ExportConfig): Promise<string> => {
  try {
    const data = generateMockData(config.dataType, config.columns, 30) // Limit rows for PDF
    
    // Create PDF document
    const pdf = new jsPDF('p', 'mm', 'a4')
    
    // Add title
    pdf.setFontSize(18)
    pdf.text(`${config.dataType.charAt(0).toUpperCase() + config.dataType.slice(1)} Export`, 20, 20)
    
    pdf.setFontSize(12)
    pdf.text(`Generated on: ${new Date().toLocaleDateString()}`, 20, 30)
    pdf.text(`Total Records: ${data.length}`, 20, 40)
    
    // Prepare table data
    const tableData = data.map(row => 
      config.columns.map(col => String(row[col] || ''))
    )
    
    // Add table
    const startY = 50
    pdf.autoTable({
      head: config.includeHeaders ? [config.columns] : [],
      body: tableData,
      startY,
      styles: {
        fontSize: 8,
        cellPadding: 2
      },
      headStyles: {
        fillColor: [66, 139, 202],
        textColor: 255
      },
      alternateRowStyles: {
        fillColor: [245, 245, 245]
      },
      margin: { top: 20, right: 20, bottom: 20, left: 20 }
    })
    
    // Save PDF
    const fileName = `${config.fileName}.pdf`
    pdf.save(fileName)
    
    return fileName
  } catch (error) {
    console.error('PDF export failed:', error)
    throw new Error('Failed to export to PDF')
  }
}

// Export to JSON
export const exportToJSON = async (config: ExportConfig): Promise<string> => {
  try {
    const data = generateMockData(config.dataType, config.columns, 100)
    
    // Create export object
    const exportData = {
      metadata: {
        exportDate: new Date().toISOString(),
        dataType: config.dataType,
        totalRecords: data.length,
        columns: config.columns,
        filters: config.filters,
        dateRange: config.dateRange
      },
      data: data
    }
    
    // Convert to JSON string with formatting
    const jsonContent = JSON.stringify(exportData, null, 2)
    
    // Create blob and save
    const blob = new Blob([jsonContent], { type: 'application/json' })
    const fileName = `${config.fileName}.json`
    saveAs(blob, fileName)
    
    return fileName
  } catch (error) {
    console.error('JSON export failed:', error)
    throw new Error('Failed to export to JSON')
  }
}

// Bulk export multiple formats
export const bulkExport = async (configs: ExportConfig[]): Promise<{ success: boolean; results: Array<{ config: ExportConfig; success: boolean; fileName?: string; error?: string }> }> => {
  const results = []
  
  for (const config of configs) {
    try {
      let fileName: string
      
      switch (config.format) {
        case 'excel':
          fileName = await exportToExcel(config)
          break
        case 'csv':
          fileName = await exportToCSV(config)
          break
        case 'pdf':
          fileName = await exportToPDF(config)
          break
        case 'json':
          fileName = await exportToJSON(config)
          break
        default:
          throw new Error(`Unsupported format: ${config.format}`)
      }
      
      results.push({ config, success: true, fileName })
    } catch (error) {
      results.push({ 
        config, 
        success: false, 
        error: error instanceof Error ? error.message : 'Unknown error' 
      })
    }
  }
  
  const allSuccessful = results.every(r => r.success)
  
  return {
    success: allSuccessful,
    results
  }
}

// Export with compression (ZIP)
export const exportWithCompression = async (config: ExportConfig): Promise<string> => {
  try {
    // For now, just export normally
    // In a real implementation, you would use a library like JSZip
    switch (config.format) {
      case 'excel':
        return await exportToExcel(config)
      case 'csv':
        return await exportToCSV(config)
      case 'pdf':
        return await exportToPDF(config)
      case 'json':
        return await exportToJSON(config)
      default:
        throw new Error(`Unsupported format: ${config.format}`)
    }
  } catch (error) {
    console.error('Compressed export failed:', error)
    throw new Error('Failed to export with compression')
  }
}

// Get export statistics
export const getExportStats = (config: ExportConfig) => {
  const data = generateMockData(config.dataType, config.columns, 1000)
  
  return {
    totalRecords: data.length,
    estimatedFileSize: estimateFileSize(config, data),
    supportedFormats: ['excel', 'csv', 'pdf', 'json'],
    compressionSupported: config.format !== 'pdf' // PDFs are already compressed
  }
}

// Estimate file size
const estimateFileSize = (config: ExportConfig, data: any[]): string => {
  let baseSize = 0
  
  // Estimate based on format
  switch (config.format) {
    case 'excel':
      baseSize = data.length * config.columns.length * 20 // Rough estimate
      break
    case 'csv':
      baseSize = data.length * config.columns.length * 15
      break
    case 'pdf':
      baseSize = data.length * config.columns.length * 30
      break
    case 'json':
      baseSize = data.length * config.columns.length * 25
      break
  }
  
  // Convert to readable format
  if (baseSize < 1024) {
    return `${baseSize} B`
  } else if (baseSize < 1024 * 1024) {
    return `${(baseSize / 1024).toFixed(1)} KB`
  } else {
    return `${(baseSize / (1024 * 1024)).toFixed(1)} MB`
  }
}


