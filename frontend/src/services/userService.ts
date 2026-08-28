import api from "../api/api";
import type { User } from "../types/User";
import type { UpdateUserRequest } from "../types/UpdateUserRequest";


export const getProfile = async (): Promise<User> => {

    const response =
        await api.get<User>("/users/me");

    return response.data;

};


export const updateProfile = async (
    data: UpdateUserRequest
): Promise<User> => {

    const response =
        await api.put<User>("/users/me", data);

    return response.data;

};

export const exportMyData = async () => {

    const response =
        await api.get("/users/me/export");

    return response.data;

};