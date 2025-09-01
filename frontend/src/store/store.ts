import { configureStore } from '@reduxjs/toolkit'
import authReducer from './slices/authSlice'
import uiReducer from './slices/uiSlice'
import productsReducer from './slices/productsSlice'
import inventoryReducer from './slices/inventorySlice'
import warehousesReducer from './slices/warehousesSlice'
import purchasingReducer from './slices/purchasingSlice'
import salesReducer from './slices/salesSlice'

export const store = configureStore({
  reducer: {
    auth: authReducer,
    ui: uiReducer,
    products: productsReducer,
    inventory: inventoryReducer,
    warehouses: warehousesReducer,
    purchasing: purchasingReducer,
    sales: salesReducer,
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware({
      serializableCheck: {
        ignoredActions: ['persist/PERSIST'],
      },
    }),
})

export type RootState = ReturnType<typeof store.getState>
export type AppDispatch = typeof store.dispatch
