
import { useEffect, useState } from "react";

import Card from "../../components/UI/Card/Card";
import Button from "../../components/UI/Button/Button";
import ProgressBar from "../../components/UI/ProgressBar/ProgressBar";
import QuestionCard from "../../components/UI/QuestionCard/QuestionCard";
import { useAuth } from "../../hooks/useAuth";
import { completeDiagnostic } from "../../services/questionService";


import {
    getDiagnosticQuestions,
    answerQuestion
} from "../../services/questionService";

import type {
    Question,
    AnswerQuestionResponse
} from "../../types/Question";

import { useNavigate } from "react-router-dom";

export default function Diagnostic() {

    const navigate = useNavigate();
    const { user, updateUser } = useAuth();

    const [completing, setCompleting] = useState(false);

    const [questions, setQuestions] = useState<Question[]>([]);
    const [currentIndex, setCurrentIndex] = useState(0);

    const [answerResult, setAnswerResult] =
        useState<AnswerQuestionResponse | null>(null);

    const [loading, setLoading] = useState(true);
    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState("");

    const [completed, setCompleted] = useState(false);

    useEffect(() => {

        async function loadQuestions() {

            try {
                setLoading(true);
                setError("");

                const data = await getDiagnosticQuestions();

                if (!data || data.length === 0) {
                    setError("Nenhuma questão disponível para o diagnóstico.");
                    return;
                }

                setQuestions(data);

            } catch (err: any) {

                console.error("Erro ao carregar diagnóstico:", err);

                setError(
                    err.response?.data?.message ||
                    "Não foi possível carregar as questões."
                );

            } finally {
                setLoading(false);
            }
        }

        loadQuestions();

    }, []);

    useEffect(() => {
    if (!completed) return;

    const timer = setTimeout(() => {
        navigate("/dashboard", { replace: true });
    }, 2000);

    return () => clearTimeout(timer);

}, [completed, navigate]);

    const currentQuestion = questions[currentIndex];

    const totalQuestions = questions.length;

    const progress = totalQuestions > 0
        ? Math.round(((currentIndex + 1) / totalQuestions) * 100)
        : 0;

    async function handleAnswer(alternativeId: number) {

        if (!currentQuestion || submitting || answerResult) {
            return;
        }

        try {

            setSubmitting(true);

            const result = await answerQuestion(
                currentQuestion.id,
                alternativeId
            );

            setAnswerResult(result);

        } catch (err: any) {

            console.error("Erro ao registrar resposta:", err);

            setError(
                err.response?.data?.message ||
                "Não foi possível registrar sua resposta."
            );

        } finally {
            setSubmitting(false);
        }
    }

    async function handleNext() {


    console.log("handleNext executado");
    console.log("currentIndex:", currentIndex);
    console.log("totalQuestions:", totalQuestions);
    console.log("answerResult:", answerResult);

    if (!answerResult || completing) {
        return;
    }

    if (currentIndex + 1 < totalQuestions) {

        setCurrentIndex(currentIndex + 1);
        setAnswerResult(null);

        return;
    }

    try {

        setCompleting(true);
        setError("");

        console.log("Iniciando conclusão do diagnóstico");

        await completeDiagnostic(
            questions.map(question => question.id)
        );

        console.log("Diagnóstico concluído no backend");
        
        if (user) {
            updateUser({
                ...user,
                diagnosticCompleted: true
            });
        }

        setCompleted(true);

    } catch (err: any) {

        console.error(
            "Erro ao concluir diagnóstico:",
            err
        );

        setError(
            err.response?.data?.message ||
            "Não foi possível concluir o diagnóstico."
        );

    } finally {
        setCompleting(false);
    }
}

    if (loading) {

        return (
            <div className="min-h-screen flex items-center justify-center bg-slate-50">
                <p className="text-gray-600">
                    Preparando seu diagnóstico...
                </p>
            </div>
        );
    }

    if (error) {

        return (
            <div className="min-h-screen flex items-center justify-center bg-slate-50 px-6">
                <Card>
                    <div className="w-[500px] text-center space-y-4">
                        <h2 className="text-xl font-bold text-red-600">
                            Não foi possível carregar o diagnóstico
                        </h2>

                        <p className="text-gray-600">
                            {error}
                        </p>

                        <Button onClick={() => window.location.reload()}>
                            Tentar novamente
                        </Button>
                    </div>
                </Card>
            </div>
        );
    }

    if (completed) {

        return (
            <div className="min-h-screen flex items-center justify-center bg-slate-50 px-6">
                <Card>
                    <div className="w-[500px] text-center space-y-4">
                        <h1 className="text-3xl font-bold">
                            Diagnóstico concluído!
                        </h1>

                        <p className="text-gray-600">
                            Você respondeu às {totalQuestions} questões.
                        </p>

                        <p className="text-blue-600 font-semibold">
                            Suas respostas foram registradas.
                        </p>

                        <p className="text-sm text-gray-500">
                        Estamos preparando sua experiência. Você será redirecionado ao dashboard...
                    </p>
                    </div>
                </Card>
            </div>
        );
    }

    if (!currentQuestion) {
        return null;
    }

    return (

        <div className="
            min-h-screen
            bg-slate-50
            flex
            justify-center
            items-center
            px-6
            py-8
        ">

            <Card>

                <div className="w-[500px]">

                    <h1 className="
                        text-3xl
                        font-bold
                        text-center
                        mb-2
                    ">
                        Diagnóstico Inicial
                    </h1>

                    <p className="
                        text-center
                        text-gray-500
                        mb-8
                    ">
                        Vamos descobrir seu nível atual.
                    </p>

                    <div className="mb-8">

                        <div className="
                            flex
                            justify-between
                            mb-2
                        ">

                            <span>
                                Questão {currentIndex + 1} de {totalQuestions}
                            </span>

                            <span>
                                {progress}%
                            </span>

                        </div>

                        <ProgressBar progress={progress} />

                    </div>

                    <QuestionCard
                        key={currentQuestion.id}
                        number={currentIndex + 1}
                        question={currentQuestion}
                        answered={!!answerResult}
                        selectedAlternativeId={
                            answerResult?.selectedAlternativeId
                        }
                        correctAlternativeId={
                            answerResult?.correctAlternativeId
                        }
                        onAnswer={handleAnswer}
                    />

                    {submitting && (
                        <p className="text-center text-gray-500 mt-4">
                            Registrando resposta...
                        </p>
                    )}

                    {answerResult && (

                        <div className="mt-6 flex justify-end">

                            <Button
                            onClick={handleNext}
                            disabled={completing}
                            >
                            {completing
                            ? "Finalizando..."
                            : currentIndex + 1 === totalQuestions
                            ? "Finalizar diagnóstico"
                            : "Próxima questão"
                            }
                            </Button>

                        </div>
                    )}

                </div>

            </Card>

        </div>
    );
}
