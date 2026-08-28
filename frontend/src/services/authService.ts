import  api  from "../api/api";
import type { User } from "../types/User";

interface ChangePasswordRequest {
    currentPassword: string;
    newPassword: string;
}

export const changePassword = async (
    data: ChangePasswordRequest
): Promise<void> => {

    await api.post(
        "/auth/change-password",
        data
    );

};

export const login = async (
    email: string,
    password: string
): Promise<User> => {

    const response = await api.post<User>("/auth/login", {
        email,
        password
    });

    return response.data;
};

export const register = async (
    name: string,
    email: string,
    password: string
): Promise<User> => {

    const response = await api.post<User>("/auth/register", {
        name,
        email,
        password
    });

    return response.data;
};

export async function logoutAll() {
    return api.post("/auth/logout-all");
}