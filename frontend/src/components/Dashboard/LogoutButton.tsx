import { LogOut } from "lucide-react";
import { useAuth } from "../../contexts/AuthContext";

export default function LogoutButton() {

    const { logout } = useAuth();

    return (
        <button
            onClick={logout}
            className="
                flex
                items-center
                gap-2
                text-red-600
                hover:text-red-700
                font-semibold
            "
        >

            <LogOut size={20} />

            Sair

        </button>
    );
}