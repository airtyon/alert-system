# Alert UI

React-based web dashboard for the Alert System. Provides real-time monitoring of triggered warnings and management of alert rules.

## Overview

The Alert UI is a single-page application that:

- **Displays real-time warnings** via Server-Sent Events (SSE)
- **Shows live statistics** of log types being processed
- **Manages alert rules** with full CRUD operations
- **Provides visual feedback** for charger status and alerts

## Screenshots

### Warnings Page
- Real-time stream of triggered alerts
- Connection status indicator
- Log type statistics panel
- Warning cards with charger details

### Alerts Page
- List of configured alert rules
- Create/Edit/Delete functionality
- Active/Inactive status badges

## Technology Stack

- **React 19** - UI framework
- **TypeScript 5.9** - Type safety
- **Vite 7** - Build tool and dev server
- **TailwindCSS 4** - Styling
- **React Query (TanStack Query)** - Server state management
- **React Router DOM 7** - Client-side routing
- **Axios** - HTTP client

## Project Structure

```
src/
├── App.tsx                    # Root component with routing
├── main.tsx                   # Application entry point
├── api/
│   └── alertApi.ts            # API client and endpoints
├── components/
│   ├── Layout.tsx             # Page layout with navigation
│   ├── AlertForm.tsx          # Alert create/edit form
│   └── ui/
│       ├── Button.tsx         # Reusable button component
│       ├── Card.tsx           # Card container component
│       ├── Badge.tsx          # Status badge component
│       ├── Modal.tsx          # Modal dialog component
│       └── index.ts           # UI component exports
├── hooks/
│   ├── useAlerts.ts           # Alert CRUD operations
│   ├── useWarningStream.ts    # SSE hook for warnings
│   └── useStatsStream.ts      # SSE hook for statistics
├── pages/
│   ├── WarningsPage.tsx       # Real-time warnings view
│   └── AlertsPage.tsx         # Alert management view
└── types/
    └── alert.ts               # TypeScript type definitions
```

## Key Features

### Real-time Warning Stream

Connects to the backend SSE endpoint and displays warnings as they arrive:

```typescript
// useWarningStream.ts
const eventSource = new EventSource('/api/warnings/stream');

eventSource.addEventListener('warning', (event) => {
  const warning: Warning = JSON.parse(event.data);
  setWarnings(prev => [warning, ...prev].slice(0, maxWarnings));
});
```

Features:
- Auto-reconnection on connection loss
- Maximum 100 warnings in memory
- Clear all functionality
- Connection status indicator

### Statistics Panel

Displays log type counts aggregated by the stream processor:

```typescript
// useStatsStream.ts
eventSource.addEventListener('stat', (event) => {
  const stat: LogTypeStat = JSON.parse(event.data);
  setStats(prev => ({ ...prev, [stat.logType]: stat.count }));
});
```

### Alert Management

Full CRUD operations using React Query:

```typescript
// useAlerts.ts
export function useAlerts() {
  return useQuery({ queryKey: ['alerts'], queryFn: alertApi.getAlerts });
}

export function useCreateAlert() {
  return useMutation({
    mutationFn: alertApi.createAlert,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['alerts'] })
  });
}
```

## Data Types

### Alert
```typescript
interface Alert {
  id: string;
  user?: string;
  expression: Expression;
  active: boolean;
}
```

### Expression
```typescript
interface Expression {
  attribute: 'TEMPERATURE' | 'VOLTAGE' | 'CURRENT' | 'STATUS';
  condition: 'LESS' | 'LESS_OR_EQUAL' | 'EQUAL' | 'GREATER' | 'GREATER_OR_EQUAL' | 'NOT_EQUAL';
  value: string | number;
}
```

### Warning
```typescript
interface Warning {
  user: string;
  chargerId: string;
  timestamp: string;
  temperature: number;
  voltage: number;
  current: number;
  errorCode: string;
  status: string;
}
```

## Routes

| Path | Component | Description |
|------|-----------|-------------|
| `/` | Redirect | Redirects to `/warnings` |
| `/warnings` | WarningsPage | Real-time warning stream |
| `/alerts` | AlertsPage | Alert rule management |

## API Integration

The UI communicates with the Alert Manager backend:

```typescript
// alertApi.ts
const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' }
});

export const alertApi = {
  getAlerts: () => api.get<Alert[]>('/alerts'),
  createAlert: (request) => api.post('/alerts', request),
  updateAlert: (id, request) => api.put(`/alerts/${id}`, request),
  deleteAlert: (id) => api.delete(`/alerts/${id}`)
};

// SSE Endpoints
export const WARNINGS_STREAM_URL = '/api/warnings/stream';
export const STATS_STREAM_URL = '/api/stats/stream';
```

## Building & Running

### Prerequisites
- Node.js 20+
- npm or yarn

### Development

```bash
npm install
npm run dev
```

Development server runs at `http://localhost:5173` with hot module replacement.

### Production Build

```bash
npm run build
npm run preview
```

Builds static assets to `dist/` directory.

### Linting

```bash
npm run lint
```

### Docker

```bash
docker build -t alert-ui .
docker run -p 3000:80 alert-ui
```

Production build served via nginx on port 80.

## Configuration

### API Proxy (Development)

Vite proxies API requests to the backend:

```typescript
// vite.config.ts
export default defineConfig({
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
});
```

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `VITE_API_URL` | `/api` | Backend API base URL |

## Component Documentation

### AlertForm

Reusable form for creating and editing alerts:

```tsx
<AlertForm
  initialData={selectedAlert}    // Optional: for edit mode
  onSubmit={handleSubmit}        // Callback with Expression
  onCancel={handleClose}         // Cancel callback
  isLoading={mutation.isPending} // Loading state
/>
```

### Warning Card

Displays warning details with visual hierarchy:
- Charger ID badge
- Status badge with color coding
- Timestamp
- Telemetry grid (temperature, voltage, current)
- User attribution

### Stats Panel

Grid of log type statistics:
- Updates every 10 seconds (from backend window)
- Shows count per log type
- Responsive grid layout

## Styling

TailwindCSS utility classes with custom design system:

- **Colors**: Indigo primary, red for warnings/errors, green for success
- **Components**: Cards with shadows, badges for status, buttons with variants
- **Layout**: Responsive grid, max-width containers
- **Animations**: Pulse for connection status, spin for loading

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

Requires EventSource (SSE) support for real-time features.
