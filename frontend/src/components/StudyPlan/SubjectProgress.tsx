import Card from "../UI/Card/Card";
import ProgressBar from "../UI/ProgressBar/ProgressBar";
import StudyTopic from "./StudyTopic";

import type { StudyPlanTopic } from "../../types/StudyPlan";


interface SubjectProgressProps {

    subject: string;

    progress: number;

    topics: StudyPlanTopic[];

    onCompleteTopic: (
        topicId: number
    ) => void;

}


export default function SubjectProgress({

    subject,
    progress,
    topics,
    onCompleteTopic

}: SubjectProgressProps) {

    return (

        <Card>

            <h2 className="
                text-xl
                font-bold
                mb-4
            ">
                {subject}
            </h2>


            <div className="
                flex
                justify-between
                mb-2
                text-sm
            ">

                <span>
                    Progresso
                </span>

                <span className="font-semibold">
                    {progress.toFixed(1)}%
                </span>

            </div>


            <ProgressBar
                progress={progress}
                color="bg-blue-600"
            />


            <div className="
                mt-6
                space-y-3
            ">

                {
                    topics.map((topic) => (

                        <StudyTopic
                            key={topic.id}
                            title={topic.topic}
                            completed={topic.completed}
                            onClick={() =>
                                onCompleteTopic(topic.id)
                            }
                        />

                    ))
                }

            </div>


        </Card>

    );
}