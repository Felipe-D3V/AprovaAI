import { BrowserRouter, Routes, Route } from "react-router-dom";

import Home from "../pages/Home/Home";
import Login from "../pages/Login/Login";
import Register from "../pages/Register/Register";
import Dashboard from "../pages/Dashboard/Dashboard";
import Diagnostic from "../pages/Diagnostic/Diagnostic";
import DiagnosticResult from "../pages/DiagnosticResult/DiagnosticResult";
import StudyPlan from "../pages/StudyPlan/StudyPlan";
import Questions from "../pages/Questions/Questions";
import Statistics from "../pages/Statistics/Statistics"
import Profile from "../pages/Profile/Profile";
import Settings from "../pages/Settings/Settings";
import PrivateRoute from "./PrivateRoute";
import History from "../pages/History/History";
import QuestionReview from "../pages/QuestionReview/QuestionReview";

export default function AppRoutes() {
    return (
        <BrowserRouter>
            <Routes>
                <Route
                    path="/"
                    element={<Home />}
                />

                <Route
                    path="/login"
                    element={<Login />}
                />

                <Route
                    path="/register"
                    element={<Register />}
                />

                {/* Diagnóstico inicial obrigatório */}
                <Route
                    path="/diagnostic"
                    element={
                        <PrivateRoute allowPendingDiagnostic>
                            <Diagnostic />
                        </PrivateRoute>
                    }
                />

                <Route
                    path="/diagnostic-result"
                    element={
                        <PrivateRoute allowPendingResult>
                            <DiagnosticResult />
                        </PrivateRoute>
                    }
                />

                <Route
                    path="/dashboard"
                    element={
                        <PrivateRoute>
                            <Dashboard />
                        </PrivateRoute>
                    }
                />

                <Route
                    path="/study-plan"
                    element={
                        <PrivateRoute>
                            <StudyPlan />
                        </PrivateRoute>
                    }
                />

                <Route
                    path="/questions"
                    element={
                        <PrivateRoute>
                            <Questions />
                        </PrivateRoute>
                    }
                />

                <Route
                    path="/history"
                    element={
                        <PrivateRoute>
                            <History />
                        </PrivateRoute>
                    }
                />

                <Route
                    path="/questions/:id"
                    element={
                        <PrivateRoute>
                            <QuestionReview />
                        </PrivateRoute>
                    }
                />

                <Route
                    path="/questions/:id/solve"
                    element={
                        <PrivateRoute>
                            <Questions />
                        </PrivateRoute>
                    }
                />

                <Route
                    path="/statistics"
                    element={
                        <PrivateRoute>
                            <Statistics />
                        </PrivateRoute>
                    }
                />

                <Route
                    path="/profile"
                    element={
                        <PrivateRoute>
                            <Profile />
                        </PrivateRoute>
                    }
                />

                <Route
                    path="/settings"
                    element={
                        <PrivateRoute>
                            <Settings />
                        </PrivateRoute>
                    }
                />
            </Routes>
        </BrowserRouter>
    );
}