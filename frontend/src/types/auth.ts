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

export type EventStatus = "ACTIVE" | "CANCELLED" | "FINISHED";
export type ParticipationStatus = "JOINED" | "WAITLIST" | "LEFT";

export type Event = {
  id: number;
  barId: number;
  barName: string;
  title: string;
  description: string | null;
  startTime: string;
  endTime: string;
  category: string | null;
  maxParticipants: number;
  status: EventStatus;
  createdAt: string;
};

export type Capacity = {
  eventId: number;
  maxParticipants: number;
  joinedCount: number;
  waitlistCount: number;
  availableSpots: number;
  full: boolean;
};

export type Participation = {
  id: number;
  eventId: number;
  userId: number;
  status: ParticipationStatus;
  joinedAt: string;
};

export type Bar = {
  id: number;
  name: string;
  description: string | null;
  address: string;
  latitude: string | number | null;
  longitude: string | number | null;
  opensAt: string | null;
  closesAt: string | null;
  ownerId: number | null;
  createdAt: string | null;
};

export type BarFormValues = {
  name: string;
  description: string;
  address: string;
  latitude: string;
  longitude: string;
  opensAt: string;
  closesAt: string;
};

export type CreateBarRequest = {
  name: string;
  description: string | null;
  address: string;
  latitude: number | null;
  longitude: number | null;
  opensAt: string | null;
  closesAt: string | null;
};

export type UpdateBarRequest = Omit<CreateBarRequest, never>;
