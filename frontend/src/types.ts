// Mirrors the Spring Boot DTOs in com.bytebattalion.hackathon

export type Role = "PARTICIPANT" | "TEAM_LEAD" | "JUDGE" | "ADMIN";
export type TeamMemberRole = "LEAD" | "MEMBER";
export type EventStatus = "UPCOMING" | "ACTIVE" | "COMPLETED";
export type SubmissionStatus =
  | "DRAFT"
  | "SUBMITTED"
  | "LOCKED"
  | "UNDER_REVIEW"
  | "EVALUATED";

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface ErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
}

/* ---------- auth ---------- */
export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  collegeOrCompany?: string;
  skills?: string;
  role: Role;
}

export interface AuthResponse {
  token: string;
  userId: number;
  name: string;
  email: string;
  role: Role;
}

export interface UserResponse {
  id: number;
  name: string;
  email: string;
  collegeOrCompany?: string;
  skills?: string;
  role: Role;
  createdAt: string;
}

/* ---------- problems ---------- */
export interface ProblemStatementRequest {
  title: string;
  description: string;
  track?: string;
  difficulty?: string;
  active?: boolean;
}

export interface ProblemStatementResponse {
  id: number;
  title: string;
  description: string;
  track?: string;
  difficulty?: string;
  active?: boolean;
  createdAt: string;
}

/* ---------- teams ---------- */
export interface TeamCreateRequest {
  teamName: string;
}
export interface TeamJoinRequest {
  teamCode: string;
}

export interface TeamMemberResponse {
  userId: number;
  name: string;
  email: string;
  memberRole: TeamMemberRole;
}

export interface TeamResponse {
  id: number;
  teamName: string;
  teamCode: string;
  teamLeadId: number;
  teamLeadName: string;
  problemStatement: ProblemStatementResponse | null;
  maxSize: number;
  currentSize: number;
  availableSlots: number;
  available: boolean;
  createdAt: string;
  members?: TeamMemberResponse[];
}

/* ---------- submissions ---------- */
export interface SubmissionRequest {
  repositoryUrl: string;
  description: string;
  demoUrl?: string;
}

export interface SubmissionResponse {
  id: number;
  teamId: number;
  teamName: string;
  repositoryUrl: string;
  description: string;
  demoUrl?: string;
  submittedAt?: string;
  status: SubmissionStatus;
  createdAt: string;
  updatedAt: string;
}

/* ---------- judging & scores ---------- */
export interface JudgeAssignRequest {
  judgeId: number;
  submissionId: number;
}

export interface ScoreRequest {
  innovationScore: number;
  technicalScore: number;
  uiuxScore: number;
  problemSolvingScore: number;
  presentationScore: number;
  comments?: string;
}

export interface ScoreResponse {
  id: number;
  submissionId: number;
  judgeId: number;
  judgeName: string;
  innovationScore: number;
  technicalScore: number;
  uiuxScore: number;
  problemSolvingScore: number;
  presentationScore: number;
  totalScore: number;
  averageScore: number;
  comments?: string;
  evaluatedAt: string;
}

/* ---------- events ---------- */
export interface EventRequest {
  name: string;
  description?: string;
  startDate: string; // ISO LocalDateTime e.g. 2026-08-20T09:00:00
  endDate: string;
  submissionDeadline: string;
}

export interface EventResponse {
  id: number;
  name: string;
  description?: string;
  startDate: string;
  endDate: string;
  submissionDeadline: string;
  status: EventStatus;
}

/* ---------- leaderboard / dashboard / analytics ---------- */
export interface LeaderboardEntryResponse {
  rank: number;
  teamId: number;
  teamName: string;
  problemStatementTitle?: string;
  track?: string;
  averageScore?: number;
  numberOfJudges: number;
  submissionStatus?: string;
}

export interface DashboardResponse {
  totalParticipants: number;
  totalTeams: number;
  totalSubmissions: number;
  totalJudges: number;
  submittedProjects: number;
  pendingSubmissions: number;
  evaluatedSubmissions: number;
}

export type AnalyticsPoint = Record<string, string | number>;

/* ---------- notifications ---------- */
export interface NotificationResponse {
  id: number;
  title: string;
  message: string;
  type?: string;
  read: boolean;
  createdAt: string;
}
