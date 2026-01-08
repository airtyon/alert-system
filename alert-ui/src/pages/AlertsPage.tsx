import { useState } from 'react';
import {
  useAlerts,
  useCreateAlert,
  useUpdateAlert,
  useDeleteAlert,
} from '../hooks/useAlerts';
import { Button, Card, CardContent, CardHeader, Badge, Modal } from '../components/ui';
import { AlertForm } from '../components/AlertForm';
import {
  ATTRIBUTE_LABELS,
  CONDITION_LABELS,
  type Alert,
  type Expression,
} from '../types/alert';

type ModalMode = 'create' | 'edit' | 'delete' | null;

export function AlertsPage() {
  const [modalMode, setModalMode] = useState<ModalMode>(null);
  const [selectedAlert, setSelectedAlert] = useState<Alert | null>(null);

  const { data: alerts, isLoading, error } = useAlerts();
  const createAlert = useCreateAlert();
  const updateAlert = useUpdateAlert();
  const deleteAlert = useDeleteAlert();

  const handleCreate = () => {
    setSelectedAlert(null);
    setModalMode('create');
  };

  const handleEdit = (alert: Alert) => {
    setSelectedAlert(alert);
    setModalMode('edit');
  };

  const handleDelete = (alert: Alert) => {
    setSelectedAlert(alert);
    setModalMode('delete');
  };

  const handleCloseModal = () => {
    setModalMode(null);
    setSelectedAlert(null);
  };

  const handleSubmitCreate = (expression: Expression) => {
    createAlert.mutate(
      { expression },
      {
        onSuccess: () => handleCloseModal(),
      }
    );
  };

  const handleSubmitEdit = (expression: Expression) => {
    if (!selectedAlert) return;
    updateAlert.mutate(
      { id: selectedAlert.id, request: { expression } },
      {
        onSuccess: () => handleCloseModal(),
      }
    );
  };

  const handleConfirmDelete = () => {
    if (!selectedAlert) return;
    deleteAlert.mutate(selectedAlert.id, {
      onSuccess: () => handleCloseModal(),
    });
  };

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-indigo-600" />
      </div>
    );
  }

  if (error) {
    return (
      <div className="p-4 bg-red-50 border border-red-200 rounded-lg">
        <p className="text-sm text-red-800">
          Failed to load alerts. Please try again later.
        </p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Alerts</h1>
          <p className="mt-1 text-sm text-gray-500">
            Manage alert rules for monitoring
          </p>
        </div>
        <Button onClick={handleCreate}>
          <svg
            className="w-4 h-4 mr-2"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={2}
              d="M12 4v16m8-8H4"
            />
          </svg>
          New Alert
        </Button>
      </div>

      <Card>
        <CardHeader>
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-semibold text-gray-900">Alert Rules</h2>
            <Badge variant="info">{alerts?.length ?? 0} alerts</Badge>
          </div>
        </CardHeader>
        <CardContent className="p-0">
          {!alerts || alerts.length === 0 ? (
            <div className="p-12 text-center">
              <svg
                className="w-12 h-12 mx-auto text-gray-300"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={1.5}
                  d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"
                />
              </svg>
              <p className="mt-4 text-sm text-gray-500">
                No alerts configured yet. Create your first alert to start monitoring.
              </p>
              <Button className="mt-4" onClick={handleCreate}>
                Create Alert
              </Button>
            </div>
          ) : (
            <div className="divide-y divide-gray-100">
              {alerts.map((alert) => (
                <AlertRow
                  key={alert.id}
                  alert={alert}
                  onEdit={() => handleEdit(alert)}
                  onDelete={() => handleDelete(alert)}
                />
              ))}
            </div>
          )}
        </CardContent>
      </Card>

      {/* Create Modal */}
      <Modal
        isOpen={modalMode === 'create'}
        onClose={handleCloseModal}
        title="Create New Alert"
      >
        <AlertForm
          onSubmit={handleSubmitCreate}
          onCancel={handleCloseModal}
          isLoading={createAlert.isPending}
        />
      </Modal>

      {/* Edit Modal */}
      <Modal
        isOpen={modalMode === 'edit'}
        onClose={handleCloseModal}
        title="Edit Alert"
      >
        {selectedAlert && (
          <AlertForm
            initialData={selectedAlert}
            onSubmit={handleSubmitEdit}
            onCancel={handleCloseModal}
            isLoading={updateAlert.isPending}
          />
        )}
      </Modal>

      {/* Delete Confirmation Modal */}
      <Modal
        isOpen={modalMode === 'delete'}
        onClose={handleCloseModal}
        title="Delete Alert"
      >
        <div className="space-y-4">
          <p className="text-sm text-gray-600">
            Are you sure you want to delete this alert? This action cannot be undone.
          </p>
          {selectedAlert && (
            <div className="p-3 bg-gray-50 rounded-lg">
              <p className="text-sm font-medium text-gray-900">
                {ATTRIBUTE_LABELS[selectedAlert.expression.attribute]}{' '}
                {CONDITION_LABELS[selectedAlert.expression.condition]}{' '}
                {selectedAlert.expression.value}
              </p>
            </div>
          )}
          <div className="flex justify-end gap-3 pt-4 border-t border-gray-200">
            <Button variant="secondary" onClick={handleCloseModal}>
              Cancel
            </Button>
            <Button
              variant="danger"
              onClick={handleConfirmDelete}
              isLoading={deleteAlert.isPending}
            >
              Delete
            </Button>
          </div>
        </div>
      </Modal>
    </div>
  );
}

interface AlertRowProps {
  alert: Alert;
  onEdit: () => void;
  onDelete: () => void;
}

function AlertRow({ alert, onEdit, onDelete }: AlertRowProps) {
  return (
    <div className="flex items-center justify-between px-6 py-4 hover:bg-gray-50 transition-colors">
      <div className="flex items-center gap-4">
        <div
          className={`w-10 h-10 rounded-full flex items-center justify-center ${
            alert.active ? 'bg-green-100' : 'bg-gray-100'
          }`}
        >
          <svg
            className={`w-5 h-5 ${alert.active ? 'text-green-600' : 'text-gray-400'}`}
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={2}
              d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"
            />
          </svg>
        </div>
        <div>
          <div className="flex items-center gap-2">
            <Badge variant={alert.active ? 'success' : 'default'}>
              {alert.active ? 'Active' : 'Inactive'}
            </Badge>
            <Badge>{ATTRIBUTE_LABELS[alert.expression.attribute]}</Badge>
          </div>
          <p className="mt-1 text-sm text-gray-900">
            {ATTRIBUTE_LABELS[alert.expression.attribute]}{' '}
            <span className="font-mono text-indigo-600">
              {CONDITION_LABELS[alert.expression.condition]}
            </span>{' '}
            <span className="font-semibold">{alert.expression.value}</span>
          </p>
        </div>
      </div>
      <div className="flex items-center gap-2">
        <Button variant="ghost" size="sm" onClick={onEdit}>
          <svg
            className="w-4 h-4"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={2}
              d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"
            />
          </svg>
        </Button>
        <Button variant="ghost" size="sm" onClick={onDelete}>
          <svg
            className="w-4 h-4 text-red-500"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={2}
              d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"
            />
          </svg>
        </Button>
      </div>
    </div>
  );
}
