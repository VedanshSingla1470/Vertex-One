import { BrowserRouter, Routes, Route } from "react-router-dom";
import AppLayout from "./components/layout/AppLayout";
import Dashboard from "./pages/Dashboard";
import ModulePage from "./pages/ModulePage";
import Login from "./pages/Login";

const modules = [
  "organizations",
  "memberships",
  "vendors",
  "inventory",
  "procurement",
  "finance",
  "audit",
  "settings"
];

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route element={<AppLayout />}>
          <Route index element={<Dashboard />} />
          {modules.map((module) => (
            <Route key={module} path={module} element={<ModulePage />} />
          ))}
        </Route>
      </Routes>
    </BrowserRouter>
  );
}
