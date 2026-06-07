export type UserRole = "USER" | "BAR_OWNER" | "ADMIN";
export type AuthProvider = "LOCAL" | "GOOGLE";

export type User = {
  id: number;
  email: string;
  displayName: string;
  role: UserRole;
  authProvider: AuthProvider;
  createdAt: string | null;
};

export type AuthResponse = {
  token: string;
  user: User;
};

export type UserEvent = {
  eventId: number;
  title: string;
  description: string | null;
  startTime: string;
  endTime: string;
  category: string | null;
  eventStatus: string;
  barId: number;
  barName: string;
  participationStatus: "JOINED" | "WAITLIST" | "LEFT";
  joinedAt: string;
};
