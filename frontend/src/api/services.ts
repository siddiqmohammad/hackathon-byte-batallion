import { http } from "./client";
import type {
  AnalyticsPoint,
  AuthResponse,
  DashboardResponse,
  EventRequest,
  EventResponse,
  JudgeAssignRequest,
  LeaderboardEntryResponse,
  LoginRequest,
  NotificationResponse,
  ProblemStatementRequest,
  ProblemStatementResponse,
  RegisterRequest,
  ScoreRequest,
  ScoreResponse,
  SubmissionRequest,
  SubmissionResponse,
  TeamCreateRequest,
  TeamJoinRequest,
  TeamMemberResponse,
  TeamResponse,
  UserResponse,
} from "../types";

/* /api/auth */
export const authApi = {
  register: (body: RegisterRequest) => http.post<AuthResponse>("/api/auth/register", body),
  login: (body: LoginRequest) => http.post<AuthResponse>("/api/auth/login", body),
  me: () => http.get<UserResponse>("/api/auth/me"),
};

/* /api/problems */
export const problemsApi = {
  list: (track?: string) =>
    http.get<ProblemStatementResponse[]>("/api/problems", track ? { track } : undefined),
  get: (id: number) => http.get<ProblemStatementResponse>(`/api/problems/${id}`),
  create: (body: ProblemStatementRequest) =>
    http.post<ProblemStatementResponse>("/api/problems", body),
  update: (id: number, body: ProblemStatementRequest) =>
    http.put<ProblemStatementResponse>(`/api/problems/${id}`, body),
  remove: (id: number) => http.del<void>(`/api/problems/${id}`),
};

/* /api/teams */
export const teamsApi = {
  list: (params?: { search?: string; technology?: string; availableOnly?: boolean }) =>
    http.get<TeamResponse[]>("/api/teams", params),
  available: () => http.get<TeamResponse[]>("/api/teams/available"),
  get: (id: number) => http.get<TeamResponse>(`/api/teams/${id}`),
  create: (body: TeamCreateRequest) => http.post<TeamResponse>("/api/teams", body),
  join: (teamId: number, body?: TeamJoinRequest) =>
    http.post<TeamResponse>(`/api/teams/${teamId}/join`, body),
  leave: (teamId: number) => http.del<void>(`/api/teams/${teamId}/leave`),
  members: (teamId: number) => http.get<TeamMemberResponse[]>(`/api/teams/${teamId}/members`),
  selectProblem: (teamId: number, problemId: number) =>
    http.put<TeamResponse>(`/api/teams/${teamId}/problem/${problemId}`),
};

/* /api/submissions */
export const submissionsApi = {
  saveDraft: (body: SubmissionRequest) => http.post<SubmissionResponse>("/api/submissions", body),
  get: (id: number) => http.get<SubmissionResponse>(`/api/submissions/${id}`),
  byTeam: (teamId: number) => http.get<SubmissionResponse>(`/api/submissions/team/${teamId}`),
  list: (status?: string) =>
    http.get<SubmissionResponse[]>("/api/submissions", status ? { status } : undefined),
  update: (id: number, body: SubmissionRequest) =>
    http.put<SubmissionResponse>(`/api/submissions/${id}`, body),
  finalSubmit: (id: number) => http.post<SubmissionResponse>(`/api/submissions/${id}/final-submit`),
};

/* /api/judges */
export const judgesApi = {
  assign: (body: JudgeAssignRequest) => http.post<void>("/api/judges/assign", body),
  assignedSubmissions: () =>
    http.get<SubmissionResponse[]>("/api/judges/assigned-submissions"),
};

/* /api/scores */
export const scoresApi = {
  submit: (submissionId: number, body: ScoreRequest) =>
    http.post<ScoreResponse>(`/api/scores/submission/${submissionId}`, body),
  forSubmission: (submissionId: number) =>
    http.get<ScoreResponse[]>(`/api/scores/submission/${submissionId}`),
};

/* /api/events */
export const eventsApi = {
  list: () => http.get<EventResponse[]>("/api/events"),
  get: (id: number) => http.get<EventResponse>(`/api/events/${id}`),
  create: (body: EventRequest) => http.post<EventResponse>("/api/events", body),
  update: (id: number, body: EventRequest) => http.put<EventResponse>(`/api/events/${id}`, body),
  remove: (id: number) => http.del<void>(`/api/events/${id}`),
};

/* /api/leaderboard */
export const leaderboardApi = {
  list: (params?: { track?: string; sort?: "asc" | "desc" }) =>
    http.get<LeaderboardEntryResponse[]>("/api/leaderboard", params),
};

/* /api/admin */
export const adminApi = {
  dashboard: () => http.get<DashboardResponse>("/api/admin/dashboard"),
};

/* /api/analytics */
export const analyticsApi = {
  registrations: () => http.get<AnalyticsPoint[]>("/api/analytics/registrations"),
  teamsByTrack: () => http.get<AnalyticsPoint[]>("/api/analytics/teams-by-track"),
  leaderboard: () => http.get<LeaderboardEntryResponse[]>("/api/analytics/leaderboard"),
};

/* /api/notifications */
export const notificationsApi = {
  list: (params?: { unreadOnly?: boolean; limit?: number }) =>
    http.get<NotificationResponse[]>("/api/notifications", params),
  unreadCount: () => http.get<number>("/api/notifications/unread-count"),
  markRead: (id: number) => http.put<void>(`/api/notifications/${id}/read`),
  markAllRead: () => http.put<void>("/api/notifications/read-all"),
};
