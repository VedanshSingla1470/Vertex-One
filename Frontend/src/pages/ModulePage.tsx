import { useLocation } from "react-router-dom";

const descriptions: Record<string, string> = {
  organizations: "Manage organization profiles and business workspaces.",
  memberships: "Manage organization members, roles, and access.",
  vendors: "Manage vendor categories and vendor contacts.",
  inventory: "Track inventory, stock operations, and requisitions.",
  procurement: "Manage purchase requisitions and purchase orders.",
  finance: "Manage expenses, invoices, and financial operations.",
  audit: "Review recorded system and business activities.",
  settings: "Configure your workspace preferences."
};

export default function ModulePage() {
  const location = useLocation();
  const module = location.pathname.replace("/", "") || "overview";
  const title = module.charAt(0).toUpperCase() + module.slice(1);

  return (
    <div className="mx-auto max-w-7xl">
      <p className="text-sm font-medium text-indigo-600">VERTEX ONE MODULE</p>
      <h1 className="mt-2 text-3xl font-bold text-slate-900">{title}</h1>
      <p className="mt-2 text-sm text-slate-500">
        {descriptions[module] ?? "Manage this area of your workspace."}
      </p>

      <div className="mt-8 rounded-xl border border-dashed border-slate-300 bg-white p-10 text-center">
        <h2 className="font-semibold text-slate-800">Module foundation created</h2>
        <p className="mx-auto mt-2 max-w-lg text-sm leading-6 text-slate-500">
          This module is ready for its frontend implementation. API integration,
          data tables, forms, permissions, and workflows will be added in the
          corresponding development phase.
        </p>
      </div>
    </div>
  );
}
