import { useState } from "react";

import Card from "../UI/Card/Card";
import Button from "../UI/Button/Button";
import Modal from "../UI/Modal/Modal";
import { useAuth } from "../../contexts/AuthContext";

import { changePassword, logoutAll } from "../../services/authService";



export default function SecuritySettings() {


    const { logout } = useAuth();

    const [isOpen, setIsOpen] =
        useState(false);

    const [currentPassword, setCurrentPassword] =
        useState("");

    const [newPassword, setNewPassword] =
        useState("");

    const [confirmPassword, setConfirmPassword] =
        useState("");

    const [message, setMessage] =
        useState("");


    async function handleLogoutAll() {

    setMessage("");

    try {

        await logoutAll();
        
        logout();

        setMessage(
            "Todas as sessões foram encerradas."
        );

    } catch (error) {

        console.error(
            "Erro ao encerrar sessões:",
            error
        );

        setMessage(
            "Não foi possível encerrar as sessões."
        );

    }

}
    


    async function handleChangePassword() {

        setMessage("");


        if (newPassword !== confirmPassword) {

            setMessage(
                "As novas senhas não coincidem."
            );

            return;

        }


        if (newPassword.length < 8) {

            setMessage(
                "A nova senha deve possuir no mínimo 8 caracteres."
            );

            return;

        }


        try {

            await changePassword({
                currentPassword,
                newPassword
            });


            setMessage(
                "Senha alterada com sucesso!"
            );


            setCurrentPassword("");
            setNewPassword("");
            setConfirmPassword("");


        } catch (error) {

            console.error(
                "Erro ao alterar senha:",
                error
            );

            setMessage(
                "Não foi possível alterar a senha."
            );

        }

    }

    

    return (

        <>

            <Card title="Segurança">

                <div className="space-y-4">

                    <Button
                        variant="secondary"
                        onClick={() =>
                            setIsOpen(true)
                        }
                    >
                        Alterar Senha
                    </Button>


                    <Button
                        variant="secondary"
                        onClick={handleLogoutAll}
                    >
                    Encerrar todas as sessões
                    </Button>

                </div>

            </Card>


            <Modal
                isOpen={isOpen}
                close={() => {
                    setIsOpen(false);
                    setMessage("");
                }}
            >

                <h2 className="
                    text-2xl
                    font-bold
                    mb-6
                    dark:text-white
                ">
                    Alterar Senha
                </h2>


                <div className="space-y-4">


                    <div>

                        <label className="
                            block
                            text-sm
                            font-medium
                            mb-1
                            dark:text-gray-200
                        ">
                            Senha atual
                        </label>

                        <input
                            type="password"
                            value={currentPassword}
                            onChange={(event) =>
                                setCurrentPassword(
                                    event.target.value
                                )
                            }
                            className="
                                w-full
                                border
                                rounded-lg
                                px-3
                                py-2
                                dark:bg-gray-700
                                dark:text-white
                                dark:border-gray-600
                            "
                        />

                    </div>


                    <div>

                        <label className="
                            block
                            text-sm
                            font-medium
                            mb-1
                            dark:text-gray-200
                        ">
                            Nova senha
                        </label>

                        <input
                            type="password"
                            value={newPassword}
                            onChange={(event) =>
                                setNewPassword(
                                    event.target.value
                                )
                            }
                            className="
                                w-full
                                border
                                rounded-lg
                                px-3
                                py-2
                                dark:bg-gray-700
                                dark:text-white
                                dark:border-gray-600
                            "
                        />

                    </div>


                    <div>

                        <label className="
                            block
                            text-sm
                            font-medium
                            mb-1
                            dark:text-gray-200
                        ">
                            Confirmar nova senha
                        </label>

                        <input
                            type="password"
                            value={confirmPassword}
                            onChange={(event) =>
                                setConfirmPassword(
                                    event.target.value
                                )
                            }
                            className="
                                w-full
                                border
                                rounded-lg
                                px-3
                                py-2
                                dark:bg-gray-700
                                dark:text-white
                                dark:border-gray-600
                            "
                        />

                    </div>


                    {
                        message && (

                            <p className="
                                text-sm
                                text-red-500
                            ">
                                {message}
                            </p>

                        )
                    }


                    <Button
                        onClick={handleChangePassword}
                    >
                        Salvar Nova Senha
                    </Button>

                </div>

            </Modal>

        </>

    );

}