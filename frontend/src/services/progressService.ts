import api from "../api/api";
import type { Progress } from "../types/Progress";

export const getProgress = async (): Promise<Progress> => {

    const response = await api.get<Progress>(
        "/users/me/progress"
    );

    return response.data;
};