import { useNavigate } from "react-router-dom";

import type { Question } from "../../../types/Question";


interface QuestionListItemProps {
    question: Question;
    number: number;
}


export default function QuestionListItem({
    question,
    number
}: QuestionListItemProps) {

    const navigate = useNavigate();


    return (

        <button
            onClick={() =>
                navigate(`/questions/${question.id}/solve`)
            }
            className="
                w-full
                text-left
                bg-white
                dark:bg-gray-800
                border
                border-gray-200
                dark:border-gray-700
                rounded-xl
                px-5
                py-4
                transition
                hover:border-blue-500
                hover:bg-blue-50
                dark:hover:bg-gray-700
                group
            "
        >

            <div className="
                flex
                items-center
                justify-between
                gap-4
            ">

                <div className="min-w-0">

                    <p className="
                        font-semibold
                        text-gray-900
                        dark:text-white
                        truncate
                    ">

                        Questão {number}

                        <span className="
                            mx-2
                            text-gray-400
                        ">
                            —
                        </span>

                        {question.source}

                        {question.year && (
                            <>
                                <span className="
                                    mx-2
                                    text-gray-400
                                ">
                                    —
                                </span>

                                {question.year}
                            </>
                        )}

                    </p>


                    <p className="
                        text-sm
                        text-gray-500
                        dark:text-gray-400
                        mt-1
                    ">
                        {question.subject}
                    </p>

                </div>


                <span className="
                    text-blue-600
                    group-hover:translate-x-1
                    transition
                ">
                    →
                </span>

            </div>

        </button>

    );

}