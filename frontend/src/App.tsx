import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";
import Layout from "./components/Layout";
import ProtectedRoute from "./components/ProtectedRoute";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import OverviewPage from "./pages/OverviewPage";
import ProblemsPage from "./pages/ProblemsPage";
import TeamsPage from "./pages/TeamsPage";
import TeamDetailPage from "./pages/TeamDetailPage";
import SubmissionPage from "./pages/SubmissionPage";
import JudgingPage from "./pages/JudgingPage";
import LeaderboardPage from "./pages/LeaderboardPage";
import EventsPage from "./pages/EventsPage";
import NotificationsPage from "./pages/NotificationsPage";
import AdminPage from "./pages/AdminPage";

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route
            element={
              <ProtectedRoute>
                <Layout />
              </ProtectedRoute>
            }
          >
            <Route index element={<OverviewPage />} />
            <Route path="problems" element={<ProblemsPage />} />
            <Route path="teams" element={<TeamsPage />} />
            <Route path="teams/:id" element={<TeamDetailPage />} />
            <Route
              path="submission"
              element={
                <ProtectedRoute roles={["PARTICIPANT", "TEAM_LEAD", "ADMIN"]}>
                  <SubmissionPage />
                </ProtectedRoute>
              }
            />
            <Route
              path="judging"
              element={
                <ProtectedRoute roles={["JUDGE", "ADMIN"]}>
                  <JudgingPage />
                </ProtectedRoute>
              }
            />
            <Route path="leaderboard" element={<LeaderboardPage />} />
            <Route path="events" element={<EventsPage />} />
            <Route path="notifications" element={<NotificationsPage />} />
            <Route
              path="admin"
              element={
                <ProtectedRoute roles={["ADMIN"]}>
                  <AdminPage />
                </ProtectedRoute>
              }
            />
          </Route>
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}
