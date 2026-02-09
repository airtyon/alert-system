import { useCallback, useEffect, useRef, useState } from 'react';
import { STATS_STREAM_URL } from '../api/alertApi';
import type { LogTypeStat } from '../types/alert';

interface UseStatsStreamOptions {
  autoConnect?: boolean;
}

interface UseStatsStreamReturn {
  stats: Record<string, number>; // logType -> count
  isConnected: boolean;
  error: string | null;
  connect: () => void;
  disconnect: () => void;
}

export function useStatsStream(
  options: UseStatsStreamOptions = {}
): UseStatsStreamReturn {
  const { autoConnect = true } = options;

  // Use a Record to store stats by logType - this allows overriding instead of appending
  const [stats, setStats] = useState<Record<string, number>>({});
  const [isConnected, setIsConnected] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const eventSourceRef = useRef<EventSource | null>(null);

  const connect = useCallback(() => {
    if (eventSourceRef.current) {
      return;
    }

    setError(null);

    const eventSource = new EventSource(STATS_STREAM_URL);
    eventSourceRef.current = eventSource;

    eventSource.onopen = () => {
      setIsConnected(true);
      setError(null);
    };

    // Backend sends events with name="stat"
    eventSource.addEventListener('stat', (event) => {
      try {
        const stat: LogTypeStat = JSON.parse(event.data);
        // Override the count for this logType instead of appending
        setStats((prev) => ({
          ...prev,
          [stat.logType]: stat.count,
        }));
      } catch (e) {
        console.error('Failed to parse stat:', e);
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
  }, []);

  const disconnect = useCallback(() => {
    if (eventSourceRef.current) {
      eventSourceRef.current.close();
      eventSourceRef.current = null;
      setIsConnected(false);
    }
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
    stats,
    isConnected,
    error,
    connect,
    disconnect,
  };
}
