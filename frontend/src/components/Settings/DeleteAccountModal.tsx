import { useState } from "react";

import Modal from "../UI/Modal/Modal";
import Button from "../UI/Button/Button";

import api from "../../api/api";

import { useAuth } from "../../contexts/AuthContext";


interface DeleteAccountModalProps {

    isOpen: boolean;

    close: () => void;

}


export default function DeleteAccountModal({

    isOpen,
    close

}: DeleteAccountModalProps) {

    const { user, logout } = useAuth();

    const [email, setEmail] =
        useState("");

    const [password, setPassword] =
        useState("");

    const [confirmation, setConfirmation] =
        useState("");

    const [error, setError] =
        useState("");

    const [loading, setLoading] =
        useState(false);


    const canDelete =
        email === user?.email &&
        password.length > 0 &&
        confirmation === "EXCLUIR";


    async function handleDelete() {

        if (!canDelete) return;

        try {

            setLoading(true);
            setError("");

            await api.delete("/users/me", {

                data: {
                    email,
                    password
                }

            });

            logout();

        } catch (error) {

            console.error(
                "Erro ao excluir conta:",
                error
            );

            setError(
                "Email ou senha incorretos."
            );

        } finally {

            setLoading(false);

        }

    }


    return (

        <Modal
            isOpen={isOpen}
            close={close}
        >

            <h2 className="
                text-2xl
                font-bold
                text-red-600
                mb-4
            ">
                Excluir conta
            </h2>


            <p className="
                text-gray-600
                mb-6
            ">
                Esta ação é permanente e não poderá
                ser desfeita. Todos os seus dados
                serão excluídos.
            </p>


            <div className="space-y-4">


                <div>

                    <label className="
                        block
                        text-sm
                        font-medium
                        mb-1
                    ">
                        Email
                    </label>

                    <input
                        type="email"
                        value={email}
                        onChange={(event) =>
                            setEmail(event.target.value)
                        }
                        className="
                            w-full
                            border
                            rounded-lg
                            px-3
                            py-2
                        "
                    />

                </div>


                <div>

                    <label className="
                        block
                        text-sm
                        font-medium
                        mb-1
                    ">
                        Senha
                    </label>

                    <input
                        type="password"
                        value={password}
                        onChange={(event) =>
                            setPassword(event.target.value)
                        }
                        className="
                            w-full
                            border
                            rounded-lg
                            px-3
                            py-2
                        "
                    />

                </div>


                <div>

                    <label className="
                        block
                        text-sm
                        font-medium
                        mb-1
                    ">
                        Digite <strong>EXCLUIR</strong> para confirmar
                    </label>

                    <input
                        type="text"
                        value={confirmation}
                        onChange={(event) =>
                            setConfirmation(event.target.value)
                        }
                        className="
                            w-full
                            border
                            rounded-lg
                            px-3
                            py-2
                        "
                    />

                </div>


                {error && (

                    <p className="
                        text-red-600
                        text-sm
                    ">
                        {error}
                    </p>

                )}


                <div className="
                    flex
                    justify-end
                    gap-3
                    pt-2
                ">

                    <Button
                        variant="secondary"
                        onClick={close}
                    >
                        Cancelar
                    </Button>


                    <Button
                        onClick={handleDelete}
                    >
                        {loading
                            ? "Excluindo..."
                            : "Excluir conta"
                        }
                    </Button>

                </div>


            </div>

        </Modal>

    );

}