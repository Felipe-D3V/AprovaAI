import { useEffect, useState } from "react";

import AuthLayout from "../../components/Layout/AuthLayout/AuthLayout";

import ProfileHeader from "../../components/Profile/ProfileHeader";
import ProfileStats from "../../components/Profile/ProfileStats";
import Achievements from "../../components/Profile/AchievementCard";

import { getStatistics } from "../../services/statisticsService";
import { getProfile } from "../../services/userService";
import { useAuth } from "../../contexts/AuthContext";

import type { Statistic } from "../../types/Statistic";
import type { User } from "../../types/User";


export default function Profile() {

    const { updateUser } = useAuth();

    const [user, setUser] =
        useState<User | null>(null);

    const [statistics, setStatistics] =
        useState<Statistic | null>(null);

    useEffect(() => {

        async function loadProfile() {

            try {

                const userData =
                    await getProfile();

                console.log(
                    "PROFILE USER:",
                    userData
                );

                setUser(userData);

            } catch (error) {

                console.error(
                    "ERRO AO CARREGAR USUÁRIO:",
                    error
                );

            }


            try {

                const statisticsData =
                    await getStatistics();

                console.log(
                    "PROFILE STATISTICS:",
                    statisticsData
                );

                setStatistics(statisticsData);

            } catch (error) {

                console.error(
                    "ERRO AO CARREGAR ESTATÍSTICAS:",
                    error
                );

            }

        }

        loadProfile();

    }, []);


    if (!user || !statistics) {

        return (

            <AuthLayout>

                <div className="max-w-7xl mx-auto">

                    <p>
                        Carregando perfil...
                    </p>

                </div>

            </AuthLayout>

        );

    }


    return (

        <AuthLayout>

            <div className="max-w-7xl mx-auto">

                <h1 className="text-4xl font-bold mb-3 dark:text-white">
                    Meu Perfil 👤
                </h1>

                <p className="text-gray-500 mb-10">
                    Gerencie suas informações e acompanhe suas conquistas.
                </p>

                <ProfileHeader
                user={user}
                onUpdated={(updatedUser) => {

                setUser(updatedUser);

                updateUser(updatedUser);

                }}
                />

                <ProfileStats
                    progress={statistics}
                />

                <Achievements />

            </div>

        </AuthLayout>

    );

}