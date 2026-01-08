import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { alertApi } from '../api/alertApi';
import type { CreateAlertRequest } from '../types/alert';

const ALERTS_QUERY_KEY = ['alerts'] as const;

export function useAlerts() {
  return useQuery({
    queryKey: ALERTS_QUERY_KEY,
    queryFn: alertApi.getAlerts,
  });
}

export function useAlert(id: string) {
  return useQuery({
    queryKey: [...ALERTS_QUERY_KEY, id],
    queryFn: () => alertApi.getAlert(id),
    enabled: !!id,
  });
}

export function useCreateAlert() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: CreateAlertRequest) => alertApi.createAlert(request),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ALERTS_QUERY_KEY });
    },
  });
}

export function useUpdateAlert() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, request }: { id: string; request: CreateAlertRequest }) =>
      alertApi.updateAlert(id, request),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ALERTS_QUERY_KEY });
    },
  });
}

export function useDeleteAlert() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: string) => alertApi.deleteAlert(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ALERTS_QUERY_KEY });
    },
  });
}

export function useToggleAlert() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, active }: { id: string; active: boolean }) =>
      alertApi.toggleAlert(id, active),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ALERTS_QUERY_KEY });
    },
  });
}
