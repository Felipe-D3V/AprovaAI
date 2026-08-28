interface StudyTopicProps {

    title: string;

    completed: boolean;

    onClick: () => void;

}


export default function StudyTopic({

    title,
    completed,
    onClick

}: StudyTopicProps) {


    return (

        <button
            type="button"
            onClick={onClick}
            disabled={completed}
            className="
                w-full
                flex
                items-center
                gap-3
                text-gray-700
                dark:text-gray-200
                text-left
                p-2
                rounded-lg
                hover:bg-gray-100
                dark:hover:bg-gray-700
                transition
                disabled:cursor-default
            "
        >

            <span>

                {
                    completed
                    ? "✅"
                    : "○"
                }

            </span>


            <span>

                {title}

            </span>


        </button>

    );

}