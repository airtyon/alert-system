import { Routes, Route, Navigate } from 'react-router-dom';
import { Layout } from './components/Layout';
import { WarningsPage } from './pages/WarningsPage';
import { AlertsPage } from './pages/AlertsPage';

export function App() {
  return (
    <Routes>
      <Route path="/" element={<Layout />}>
        <Route index element={<Navigate to="/warnings" replace />} />
        <Route path="warnings" element={<WarningsPage />} />
        <Route path="alerts" element={<AlertsPage />} />
      </Route>
    </Routes>
  );
}
