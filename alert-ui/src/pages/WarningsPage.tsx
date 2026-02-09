import { useWarningStream } from '../hooks/useWarningStream';
import { useStatsStream } from '../hooks/useStatsStream';
import { Button, Card, CardContent, CardHeader, Badge } from '../components/ui';
import type { Warning } from '../types/alert';

function WarningCard({ warning }: { warning: Warning }) {
  const formattedTime = warning.timestamp
    ? new Date(warning.timestamp).toLocaleString()
    : 'Unknown time';

  return (
    <div className="flex items-start gap-4 p-4 bg-red-50 border border-red-200 rounded-lg">
      <div className="flex-shrink-0">
        <div className="w-10 h-10 bg-red-100 rounded-full flex items-center justify-center">
          <svg
            className="w-5 h-5 text-red-600"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={2}
              d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z"
            />
          </svg>
        </div>
      </div>
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2 mb-2">
          <Badge variant="danger">Charger {warning.chargerId}</Badge>
          <Badge variant={warning.status === 'ERROR' ? 'danger' : 'warning'}>
            {warning.status}
          </Badge>
          <span className="text-xs text-gray-500">{formattedTime}</span>
        </div>
        {warning.errorCode && (
          <p className="text-sm text-red-700 font-medium mb-2">
            Error: {warning.errorCode}
          </p>
        )}
        <div className="grid grid-cols-3 gap-4 text-sm">
          <div>
            <span className="text-gray-500">Temperature</span>
            <p className="font-semibold text-gray-900">{warning.temperature}°C</p>
          </div>
          <div>
            <span className="text-gray-500">Voltage</span>
            <p className="font-semibold text-gray-900">{warning.voltage}V</p>
          </div>
          <div>
            <span className="text-gray-500">Current</span>
            <p className="font-semibold text-gray-900">{warning.current}A</p>
          </div>
        </div>
        {warning.user && (
          <p className="mt-2 text-xs text-gray-500">User: {warning.user}</p>
        )}
      </div>
    </div>
  );
}

function ConnectionStatus({ isConnected }: { isConnected: boolean }) {
  return (
    <div className="flex items-center gap-2">
      <div
        className={`w-2 h-2 rounded-full ${
          isConnected ? 'bg-green-500 animate-pulse' : 'bg-red-500'
        }`}
      />
      <span className="text-sm text-gray-600">
        {isConnected ? 'Connected' : 'Disconnected'}
      </span>
    </div>
  );
}

function StatsPanel({ stats }: { stats: Record<string, number> }) {
  const entries = Object.entries(stats);

  if (entries.length === 0) {
    return (
      <div className="text-sm text-gray-500 text-center py-4">
        Waiting for stats...
      </div>
    );
  }

  return (
    <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-4">
      {entries.map(([logType, count]) => (
        <div
          key={logType}
          className="bg-white border border-gray-200 rounded-lg p-4 text-center"
        >
          <p className="text-2xl font-bold text-indigo-600">{count}</p>
          <p className="text-sm text-gray-600 mt-1">{logType}</p>
        </div>
      ))}
    </div>
  );
}

export function WarningsPage() {
  const { warnings, isConnected, error, clearWarnings } = useWarningStream({
    maxWarnings: 50,
  });
  const { stats, isConnected: statsConnected } = useStatsStream();

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Live Warnings</h1>
          <p className="mt-1 text-sm text-gray-500">
            Real-time stream of triggered alerts
          </p>
        </div>
        <div className="flex items-center gap-4">
          <ConnectionStatus isConnected={isConnected && statsConnected} />
          <Button variant="secondary" size="sm" onClick={clearWarnings}>
            Clear All
          </Button>
        </div>
      </div>

      {/* Stats Panel */}
      <Card>
        <CardHeader>
          <h2 className="text-lg font-semibold text-gray-900">
            Log Types (per minute)
          </h2>
        </CardHeader>
        <CardContent>
          <StatsPanel stats={stats} />
        </CardContent>
      </Card>

      {error && (
        <div className="p-4 bg-yellow-50 border border-yellow-200 rounded-lg">
          <p className="text-sm text-yellow-800">{error}</p>
        </div>
      )}

      <Card>
        <CardHeader>
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-semibold text-gray-900">
              Warning Stream
            </h2>
            <Badge variant="info">{warnings.length} warnings</Badge>
          </div>
        </CardHeader>
        <CardContent className="p-0">
          {warnings.length === 0 ? (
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
                  d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"
                />
              </svg>
              <p className="mt-4 text-sm text-gray-500">
                No warnings yet. The stream is active and waiting for alerts.
              </p>
            </div>
          ) : (
            <div className="divide-y divide-gray-100 max-h-[600px] overflow-y-auto">
              {warnings.map((warning, index) => (
                <div key={`${warning.chargerId}-${warning.timestamp}-${index}`} className="p-4">
                  <WarningCard warning={warning} />
                </div>
              ))}
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
