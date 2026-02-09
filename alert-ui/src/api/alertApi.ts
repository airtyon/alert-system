import axios from 'axios';
import type { Alert, CreateAlertRequest } from '../types/alert';

const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

export const alertApi = {
  // Get all alerts
  getAlerts: async (): Promise<Alert[]> => {
    const response = await api.get<Alert[]>('/alerts');
    return response.data;
  },

  // Get single alert by ID
  getAlert: async (id: string): Promise<Alert> => {
    const response = await api.get<Alert>(`/alerts/${id}`);
    return response.data;
  },

  // Create new alert
  createAlert: async (request: CreateAlertRequest): Promise<void> => {
    await api.post('/alerts', request);
  },

  // Update existing alert
  updateAlert: async (id: string, request: CreateAlertRequest): Promise<void> => {
    await api.put(`/alerts/${id}`, request);
  },

  // Delete alert
  deleteAlert: async (id: string): Promise<void> => {
    await api.delete(`/alerts/${id}`);
  },

  // Toggle alert active status
  toggleAlert: async (id: string, active: boolean): Promise<void> => {
    await api.patch(`/alerts/${id}/active`, { active });
  },
};

// SSE endpoint for warnings stream
export const WARNINGS_STREAM_URL = '/api/warnings/stream';

// SSE endpoint for stats stream
export const STATS_STREAM_URL = '/api/stats/stream';
