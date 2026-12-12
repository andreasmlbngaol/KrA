import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './auth/AuthContext';
import { ProtectedRoute } from './auth/ProtectedRoute';
import { ChatLauncher } from './components/ChatLauncher';
import { LoginPage } from './pages/LoginPage';
import { DashboardPage } from './pages/DashboardPage';
import { KhsPage } from './pages/KhsPage';
import { ManageKrsPage } from './pages/ManageKrsPage';
import { TokenUsagePage } from './pages/TokenUsagePage';
import { ChatHistoryPage } from './pages/ChatHistoryPage';
import { MonitoringOverviewPage } from './pages/MonitoringOverviewPage';
import { ToolCallsPage } from './pages/ToolCallsPage';
import { SolverPage } from './pages/SolverPage';
import { EvaluationPage } from './pages/EvaluationPage';
import { MonitoringGate } from './components/monitoring/MonitoringLayout';
import { SurveyPage } from './pages/SurveyPage';
import { GooeyToaster } from 'goey-toast';
import 'goey-toast/styles.css';

export function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route
            path="/dashboard"
            element={
              <ProtectedRoute>
                <DashboardPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/khs"
            element={
              <ProtectedRoute>
                <KhsPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/kelola-krs"
            element={
              <ProtectedRoute>
                <ManageKrsPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/survei"
            element={
              <ProtectedRoute>
                <SurveyPage />
              </ProtectedRoute>
            }
          />
          {/* Monitoring internal, wajib login */}
          <Route
            path="/monitoring"
            element={
              <MonitoringGate>
                <MonitoringOverviewPage />
              </MonitoringGate>
            }
          />
          <Route
            path="/monitoring/chat"
            element={
              <MonitoringGate>
                <ChatHistoryPage />
              </MonitoringGate>
            }
          />
          <Route
            path="/monitoring/token"
            element={
              <MonitoringGate>
                <TokenUsagePage />
              </MonitoringGate>
            }
          />
          <Route
            path="/monitoring/tools"
            element={
              <MonitoringGate>
                <ToolCallsPage />
              </MonitoringGate>
            }
          />
          <Route
            path="/monitoring/solver"
            element={
              <MonitoringGate>
                <SolverPage />
              </MonitoringGate>
            }
          />
          <Route
            path="/monitoring/evaluation"
            element={
              <MonitoringGate>
                <EvaluationPage />
              </MonitoringGate>
            }
          />
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
        <ChatLauncher />
        <GooeyToaster position="bottom-left" theme="light" closeButton bounce={0.45} />
      </BrowserRouter>
    </AuthProvider>
  );
}
