import type { ReactNode } from "react";
import { Navigate } from "react-router-dom";

import { useAuth } from "../hooks/useAuth";

interface Props {
    children: ReactNode;
    allowPendingDiagnostic?: boolean;
    allowPendingResult?: boolean;
}

export default function PrivateRoute({
    children,
    allowPendingDiagnostic = false,
    allowPendingResult = false
}: Props) {

    const { user } = useAuth();

    if (!user) {
        return <Navigate to="/login" replace />;
    }

    if (
    !user.diagnosticCompleted &&
    !allowPendingDiagnostic &&
    !allowPendingResult
) {
    return <Navigate to="/diagnostic" replace />;
}

    if (
        user.diagnosticCompleted &&
        allowPendingDiagnostic
    ) {
        return <Navigate to="/dashboard" replace />;
    }

    return children;
}