import Card from "../UI/Card/Card";
import ProgressBar from "../UI/ProgressBar/ProgressBar";

interface StudyProgressProps {
    progress: number;
}


export default function StudyProgress({
    progress
}: StudyProgressProps) {

    return (

        <Card>

            <h2 className="
                text-2xl
                font-bold
                mb-6
            ">
                Progresso dos Estudos
            </h2>


            <div className="
                flex
                justify-between
                mb-2
            ">

                <span>
                    Preparação Geral
                </span>

                <span>
                    {progress.toFixed(1)}%
                </span>

            </div>


            <ProgressBar progress={progress}/>


        </Card>

    );
}