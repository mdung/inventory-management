// Standard API response format from the backend
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
  path?: string;
  status?: number;
}

// Paginated response data structure
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  numberOfElements: number;
  first: boolean;
  last: boolean;
  empty: boolean;
  sort: {
    empty: boolean;
    sorted: boolean;
    unsorted: boolean;
  };
  pageable: {
    sort: {
      empty: boolean;
      sorted: boolean;
      unsorted: boolean;
    };
    offset: number;
    pageNumber: number;
    pageSize: number;
    paged: boolean;
    unpaged: boolean;
  };
}

// Standard error response
export interface ErrorResponse {
  status: number;
  message: string;
  error?: string;
  path?: string;
  timestamp?: string;
  details?: Record<string, string[]>;
}

// For pagination and sorting
export interface PaginationParams {
  page?: number;
  size?: number;
  sort?: string;
  direction?: 'asc' | 'desc';
}

// For search and filter operations
export interface SearchParams extends PaginationParams {
  query?: string;
  filters?: Record<string, any>;
}
