import { useCallback, useEffect, useRef, useState } from 'react';
import { WARNINGS_STREAM_URL } from '../api/alertApi';
import type { Warning } from '../types/alert';

interface UseWarningStreamOptions {
  maxWarnings?: number;
  autoConnect?: boolean;
}

interface UseWarningStreamReturn {
  warnings: Warning[];
  isConnected: boolean;
  error: string | null;
  connect: () => void;
  disconnect: () => void;
  clearWarnings: () => void;
}

export function useWarningStream(
  options: UseWarningStreamOptions = {}
): UseWarningStreamReturn {
  const { maxWarnings = 100, autoConnect = true } = options;

  const [warnings, setWarnings] = useState<Warning[]>([]);
  const [isConnected, setIsConnected] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const eventSourceRef = useRef<EventSource | null>(null);

  const connect = useCallback(() => {
    if (eventSourceRef.current) {
      return;
    }

    setError(null);

    const eventSource = new EventSource(WARNINGS_STREAM_URL);
    eventSourceRef.current = eventSource;

    eventSource.onopen = () => {
      setIsConnected(true);
      setError(null);
    };

    // Backend sends events with name="warning"
    eventSource.addEventListener('warning', (event) => {
      try {
        const warning: Warning = JSON.parse(event.data);
        setWarnings((prev) => {
          const updated = [warning, ...prev];
          return updated.slice(0, maxWarnings);
        });
      } catch (e) {
        console.error('Failed to parse warning:', e);
      }
    });

    eventSource.onerror = () => {
      setIsConnected(false);
      setError('Connection lost. Attempting to reconnect...');
      eventSource.close();
      eventSourceRef.current = null;

      // Auto-reconnect after 3 seconds
      setTimeout(() => {
        connect();
      }, 3000);
    };
  }, [maxWarnings]);

  const disconnect = useCallback(() => {
    if (eventSourceRef.current) {
      eventSourceRef.current.close();
      eventSourceRef.current = null;
      setIsConnected(false);
    }
  }, []);

  const clearWarnings = useCallback(() => {
    setWarnings([]);
  }, []);

  useEffect(() => {
    if (autoConnect) {
      connect();
    }

    return () => {
      disconnect();
    };
  }, [autoConnect, connect, disconnect]);

  return {
    warnings,
    isConnected,
    error,
    connect,
    disconnect,
    clearWarnings,
  };
}
