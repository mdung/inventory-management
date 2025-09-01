export interface Product {
  id: string;
  sku: string;
  name: string;
  description?: string;
  brandId: string;
  brandName?: string;
  categoryId: string;
  categoryName?: string;
  unitOfMeasure: string;
  costingMethod: string;
  standardCost: number;
  listPrice: number;
  minOrderQuantity: number;
  maxOrderQuantity: number;
  reorderPoint: number;
  economicOrderQuantity: number;
  leadTimeDays?: number;
  isSerialized: boolean;
  isLotTracked: boolean;
  isExpiryTracked: boolean;
  shelfLifeDays?: number;
  weight?: number;
  dimensions?: string;
  status: string;
  createdAt: string;
  updatedAt: string;
  // Additional frontend-only fields
  barcode?: string;
  imageUrl?: string;
  notes?: string;
  customFields?: Record<string, any>;
}
