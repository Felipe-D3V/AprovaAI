import api from "../api/api";
import type { ProgressResponse } from "../types/Progress";

export const getProgress = async (): Promise<ProgressResponse> => {

    const response = await api.get<ProgressResponse>(
        "/users/me/progress"
    );

    return response.data;
};