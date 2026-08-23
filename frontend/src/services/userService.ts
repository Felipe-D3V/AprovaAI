import  api  from "../api/api";
import type { User } from "../types/User";

export const getProfile = async (): Promise<User> => {

    const response = await api.get<User>("/users/me");

    return response.data;
};