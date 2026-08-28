import StatCard from "../Statistics/StatCard";

import type { Statistic } from "../../types/Statistic";



interface ProfileStatsProps {

    progress: Statistic;

}


export default function ProfileStats({
    progress
}: ProfileStatsProps) {

    return (

        <div
            className="
                grid
                md:grid-cols-3
                gap-6
                my-10
            "
        >

            <StatCard
                title="Dias Consecutivos"
                value="—"
                description="Em breve"
            />


            <StatCard
                title="Questões Resolvidas"
                value={progress.totalAnswered.toString()}
                description="Desde o início"
            />


            <StatCard
                title="Progresso Geral"
                value={`${progress.accuracy.toFixed(1)}%`}
                description="Taxa de acerto"
            />

        </div>

    );

}