import React, { useState, useEffect, useCallback } from 'react'
import { Search, Filter, Save, History, X, Plus, Trash2, Bookmark, BookmarkPlus } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Checkbox } from '@/components/ui/checkbox'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Badge } from '@/components/ui/badge'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog'
import { useToast } from '@/hooks/use-toast'

export interface SearchCriteria {
  id: string
  name: string
  field: string
  operator: 'equals' | 'contains' | 'starts_with' | 'ends_with' | 'greater_than' | 'less_than' | 'between' | 'in' | 'not_in'
  value: string | number | boolean | (string | number)[]
  value2?: string | number // For 'between' operator
  isActive: boolean
}

export interface SavedFilter {
  id: string
  name: string
  description?: string
  criteria: SearchCriteria[]
  createdAt: string
  lastUsed: string
  useCount: number
  isDefault: boolean
}

export interface SearchConfig {
  entityType: string
  availableFields: Array<{
    key: string
    label: string
    type: 'text' | 'number' | 'boolean' | 'date' | 'select' | 'multiselect'
    options?: string[]
  }>
  operators: Array<{
    key: string
    label: string
    types: string[]
  }>
}

interface AdvancedSearchProps {
  config: SearchConfig
  onSearch: (criteria: SearchCriteria[]) => void
  onClear: () => void
  initialCriteria?: SearchCriteria[]
  className?: string
}

const AdvancedSearch: React.FC<AdvancedSearchProps> = ({
  config,
  onSearch,
  onClear,
  initialCriteria = [],
  className = ''
}) => {
  const { toast } = useToast()
  const [searchCriteria, setSearchCriteria] = useState<SearchCriteria[]>(initialCriteria)
  const [savedFilters, setSavedFilters] = useState<SavedFilter[]>([])
  const [searchHistory, setSearchHistory] = useState<SearchCriteria[][]>([])
  const [isSaveDialogOpen, setIsSaveDialogOpen] = useState(false)
  const [filterName, setFilterName] = useState('')
  const [filterDescription, setFilterDescription] = useState('')
  const [activeTab, setActiveTab] = useState('criteria')

  // Available operators for different field types
  const getOperatorsForField = useCallback((fieldType: string) => {
    const operatorMap: Record<string, string[]> = {
      text: ['equals', 'contains', 'starts_with', 'ends_with', 'in', 'not_in'],
      number: ['equals', 'greater_than', 'less_than', 'between', 'in', 'not_in'],
      boolean: ['equals'],
      date: ['equals', 'greater_than', 'less_than', 'between'],
      select: ['equals', 'in', 'not_in'],
      multiselect: ['in', 'not_in']
    }
    return operatorMap[fieldType] || ['equals']
  }, [])

  // Get field type by key
  const getFieldType = useCallback((fieldKey: string) => {
    const field = config.availableFields.find(f => f.key === fieldKey)
    return field?.type || 'text'
  }, [config.availableFields])

  // Add new search criteria
  const addCriteria = () => {
    const newCriteria: SearchCriteria = {
      id: `criteria-${Date.now()}`,
      name: 'New Criteria',
      field: config.availableFields[0]?.key || '',
      operator: 'equals',
      value: '',
      isActive: true
    }
    setSearchCriteria(prev => [...prev, newCriteria])
  }

  // Remove search criteria
  const removeCriteria = (id: string) => {
    setSearchCriteria(prev => prev.filter(c => c.id !== id))
  }

  // Update search criteria
  const updateCriteria = (id: string, updates: Partial<SearchCriteria>) => {
    setSearchCriteria(prev => prev.map(c => 
      c.id === id ? { ...c, ...updates } : c
    ))
  }

  // Toggle criteria active state
  const toggleCriteria = (id: string) => {
    updateCriteria(id, { isActive: !searchCriteria.find(c => c.id === id)?.isActive })
  }

  // Clear all criteria
  const clearAllCriteria = () => {
    setSearchCriteria([])
    onClear()
  }

  // Execute search
  const executeSearch = () => {
    const activeCriteria = searchCriteria.filter(c => c.isActive)
    
    if (activeCriteria.length === 0) {
      toast({
        title: "Search Error",
        description: "Please add at least one search criteria",
        variant: "destructive"
      })
      return
    }

    // Validate criteria
    const validCriteria = activeCriteria.filter(c => {
      if (!c.field || !c.operator) return false
      if (c.operator === 'between' && !c.value2) return false
      if (['in', 'not_in'].includes(c.operator) && (!Array.isArray(c.value) || c.value.length === 0)) return false
      return true
    })

    if (validCriteria.length !== activeCriteria.length) {
      toast({
        title: "Search Error",
        description: "Please complete all search criteria",
        variant: "destructive"
      })
      return
    }

    // Add to search history
    setSearchHistory(prev => [activeCriteria, ...prev.slice(0, 9)]) // Keep last 10 searches
    
    // Execute search
    onSearch(activeCriteria)
    
    toast({
      title: "Search Executed",
      description: `Found ${validCriteria.length} active criteria`,
      variant: "success"
    })
  }

  // Save current search as filter
  const saveFilter = () => {
    if (!filterName.trim()) {
      toast({
        title: "Save Error",
        description: "Please provide a filter name",
        variant: "destructive"
      })
      return
    }

    const activeCriteria = searchCriteria.filter(c => c.isActive)
    if (activeCriteria.length === 0) {
      toast({
        title: "Save Error",
        description: "Please add at least one active criteria",
        variant: "destructive"
      })
      return
    }

    const newFilter: SavedFilter = {
      id: `filter-${Date.now()}`,
      name: filterName.trim(),
      description: filterDescription.trim() || undefined,
      criteria: [...activeCriteria],
      createdAt: new Date().toISOString(),
      lastUsed: new Date().toISOString(),
      useCount: 0,
      isDefault: false
    }

    setSavedFilters(prev => [...prev, newFilter])
    setFilterName('')
    setFilterDescription('')
    setIsSaveDialogOpen(false)

    toast({
      title: "Filter Saved",
      description: `"${newFilter.name}" has been saved`,
      variant: "success"
    })
  }

  // Load saved filter
  const loadFilter = (filter: SavedFilter) => {
    setSearchCriteria([...filter.criteria])
    
    // Update usage stats
    setSavedFilters(prev => prev.map(f => 
      f.id === filter.id 
        ? { ...f, lastUsed: new Date().toISOString(), useCount: f.useCount + 1 }
        : f
    ))

    toast({
      title: "Filter Loaded",
      description: `"${filter.name}" has been loaded`,
      variant: "success"
    })
  }

  // Delete saved filter
  const deleteFilter = (filterId: string) => {
    setSavedFilters(prev => prev.filter(f => f.id !== filterId))
    
    toast({
      title: "Filter Deleted",
      description: "Filter has been removed",
      variant: "success"
    })
  }

  // Load search from history
  const loadFromHistory = (criteria: SearchCriteria[]) => {
    setSearchCriteria([...criteria])
    
    toast({
      title: "Search Loaded",
      description: "Search criteria loaded from history",
      variant: "success"
    })
  }

  // Set filter as default
  const setDefaultFilter = (filterId: string) => {
    setSavedFilters(prev => prev.map(f => ({
      ...f,
      isDefault: f.id === filterId
    })))
  }

  // Load default filter on mount
  useEffect(() => {
    const defaultFilter = savedFilters.find(f => f.isDefault)
    if (defaultFilter && searchCriteria.length === 0) {
      setSearchCriteria([...defaultFilter.criteria])
    }
  }, [savedFilters, searchCriteria.length])

  return (
    <div className={`space-y-4 ${className}`}>
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Search className="h-5 w-5" />
            Advanced Search
          </CardTitle>
        </CardHeader>
        <CardContent>
          <Tabs value={activeTab} onValueChange={setActiveTab}>
            <TabsList className="grid w-full grid-cols-3">
              <TabsTrigger value="criteria">Search Criteria</TabsTrigger>
              <TabsTrigger value="saved">Saved Filters</TabsTrigger>
              <TabsTrigger value="history">Search History</TabsTrigger>
            </TabsList>

            <TabsContent value="criteria" className="space-y-4">
              {/* Search Criteria */}
              <div className="space-y-4">
                {searchCriteria.map((criteria, index) => (
                  <div key={criteria.id} className="p-4 border rounded-lg bg-muted/30">
                    <div className="flex items-center justify-between mb-3">
                      <div className="flex items-center gap-2">
                        <Checkbox
                          checked={criteria.isActive}
                          onCheckedChange={() => toggleCriteria(criteria.id)}
                        />
                        <Label className="text-sm font-medium">
                          Criteria {index + 1}
                        </Label>
                      </div>
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => removeCriteria(criteria.id)}
                      >
                        <X className="h-4 w-4" />
                      </Button>
                    </div>

                    <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
                      {/* Field Selection */}
                      <div className="space-y-2">
                        <Label className="text-xs">Field</Label>
                        <Select
                          value={criteria.field}
                          onValueChange={(value) => updateCriteria(criteria.id, { field: value })}
                        >
                          <SelectTrigger>
                            <SelectValue />
                          </SelectTrigger>
                          <SelectContent>
                            {config.availableFields.map(field => (
                              <SelectItem key={field.key} value={field.key}>
                                {field.label}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                      </div>

                      {/* Operator Selection */}
                      <div className="space-y-2">
                        <Label className="text-xs">Operator</Label>
                        <Select
                          value={criteria.operator}
                          onValueChange={(value) => updateCriteria(criteria.id, { operator: value as any })}
                        >
                          <SelectTrigger>
                            <SelectValue />
                          </SelectTrigger>
                          <SelectContent>
                            {getOperatorsForField(getFieldType(criteria.field)).map(op => (
                              <SelectItem key={op} value={op}>
                                {op.replace(/_/g, ' ').replace(/\b\w/g, l => l.toUpperCase())}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                      </div>

                      {/* Value Input */}
                      <div className="space-y-2">
                        <Label className="text-xs">Value</Label>
                        <Input
                          value={criteria.value as string}
                          onChange={(e) => updateCriteria(criteria.id, { value: e.target.value })}
                          placeholder="Enter value"
                        />
                      </div>

                      {/* Second Value for 'between' operator */}
                      {criteria.operator === 'between' && (
                        <div className="space-y-2">
                          <Label className="text-xs">To Value</Label>
                          <Input
                            value={criteria.value2 || ''}
                            onChange={(e) => updateCriteria(criteria.id, { value2: e.target.value })}
                            placeholder="Enter second value"
                          />
                        </div>
                      )}
                    </div>
                  </div>
                ))}

                {/* Add Criteria Button */}
                <Button
                  variant="outline"
                  onClick={addCriteria}
                  className="w-full"
                >
                  <Plus className="h-4 w-4 mr-2" />
                  Add Search Criteria
                </Button>

                {/* Action Buttons */}
                <div className="flex gap-2">
                  <Button onClick={executeSearch} className="flex-1">
                    <Search className="h-4 w-4 mr-2" />
                    Execute Search
                  </Button>
                  <Button variant="outline" onClick={clearAllCriteria}>
                    <X className="h-4 w-4 mr-2" />
                    Clear All
                  </Button>
                  <Dialog open={isSaveDialogOpen} onOpenChange={setIsSaveDialogOpen}>
                    <DialogTrigger asChild>
                      <Button variant="outline">
                        <Save className="h-4 w-4 mr-2" />
                        Save Filter
                      </Button>
                    </DialogTrigger>
                    <DialogContent>
                      <DialogHeader>
                        <DialogTitle>Save Search Filter</DialogTitle>
                      </DialogHeader>
                      <div className="space-y-4">
                        <div className="space-y-2">
                          <Label htmlFor="filterName">Filter Name</Label>
                          <Input
                            id="filterName"
                            value={filterName}
                            onChange={(e) => setFilterName(e.target.value)}
                            placeholder="Enter filter name"
                          />
                        </div>
                        <div className="space-y-2">
                          <Label htmlFor="filterDescription">Description (Optional)</Label>
                          <Input
                            id="filterDescription"
                            value={filterDescription}
                            onChange={(e) => setFilterDescription(e.target.value)}
                            placeholder="Enter description"
                          />
                        </div>
                        <div className="flex gap-2">
                          <Button onClick={saveFilter} className="flex-1">
                            Save Filter
                          </Button>
                          <Button 
                            variant="outline" 
                            onClick={() => setIsSaveDialogOpen(false)}
                          >
                            Cancel
                          </Button>
                        </div>
                      </div>
                    </DialogContent>
                  </Dialog>
                </div>
              </div>
            </TabsContent>

            <TabsContent value="saved" className="space-y-4">
              {/* Saved Filters */}
              <div className="space-y-3">
                {savedFilters.length === 0 ? (
                  <div className="text-center py-8 text-muted-foreground">
                    <Bookmark className="h-12 w-12 mx-auto mb-4 opacity-50" />
                    <p>No saved filters yet</p>
                    <p className="text-sm">Create and save search criteria for quick access</p>
                  </div>
                ) : (
                  savedFilters.map(filter => (
                    <div key={filter.id} className="p-4 border rounded-lg">
                      <div className="flex items-start justify-between">
                        <div className="flex-1">
                          <div className="flex items-center gap-2 mb-2">
                            <h4 className="font-medium">{filter.name}</h4>
                            {filter.isDefault && (
                              <Badge variant="secondary">Default</Badge>
                            )}
                          </div>
                          {filter.description && (
                            <p className="text-sm text-muted-foreground mb-2">
                              {filter.description}
                            </p>
                          )}
                          <div className="flex items-center gap-4 text-xs text-muted-foreground">
                            <span>Created: {new Date(filter.createdAt).toLocaleDateString()}</span>
                            <span>Used: {filter.useCount} times</span>
                            <span>Last: {new Date(filter.lastUsed).toLocaleDateString()}</span>
                          </div>
                          <div className="mt-2">
                            <Badge variant="outline" className="text-xs">
                              {filter.criteria.length} criteria
                            </Badge>
                          </div>
                        </div>
                        <div className="flex gap-2">
                          <Button
                            size="sm"
                            onClick={() => loadFilter(filter)}
                          >
                            Load
                          </Button>
                          <Button
                            size="sm"
                            variant="outline"
                            onClick={() => setDefaultFilter(filter.id)}
                          >
                            {filter.isDefault ? 'Default' : 'Set Default'}
                          </Button>
                          <Button
                            size="sm"
                            variant="outline"
                            onClick={() => deleteFilter(filter.id)}
                          >
                            <Trash2 className="h-4 w-4" />
                          </Button>
                        </div>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </TabsContent>

            <TabsContent value="history" className="space-y-4">
              {/* Search History */}
              <div className="space-y-3">
                {searchHistory.length === 0 ? (
                  <div className="text-center py-8 text-muted-foreground">
                    <History className="h-12 w-12 mx-auto mb-4 opacity-50" />
                    <p>No search history yet</p>
                    <p className="text-sm">Your recent searches will appear here</p>
                  </div>
                ) : (
                  searchHistory.map((criteria, index) => (
                    <div key={index} className="p-4 border rounded-lg">
                      <div className="flex items-center justify-between">
                        <div className="flex-1">
                          <div className="flex items-center gap-2 mb-2">
                            <History className="h-4 w-4" />
                            <span className="font-medium">Search {index + 1}</span>
                            <Badge variant="outline" className="text-xs">
                              {criteria.length} criteria
                            </Badge>
                          </div>
                          <div className="text-sm text-muted-foreground">
                            {criteria.map(c => c.field).join(', ')}
                          </div>
                        </div>
                        <Button
                          size="sm"
                          onClick={() => loadFromHistory(criteria)}
                        >
                          Load
                        </Button>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </TabsContent>
          </Tabs>
        </CardContent>
      </Card>
    </div>
  )
}

export default AdvancedSearch


