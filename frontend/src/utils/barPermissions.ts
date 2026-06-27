import type {Bar, User} from "../types/auth";

type BarOwnership = Pick<Bar, "ownerId">;

export function canManageBar(user: User | null, bar: BarOwnership | null | undefined): boolean {
    if (!user || !bar) {
        return false;
    }
    if (user.role === "ADMIN") {
        return true;
    }
    return bar.ownerId != null && bar.ownerId === user.id;
}
