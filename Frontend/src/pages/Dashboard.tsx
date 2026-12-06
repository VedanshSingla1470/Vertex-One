import {
  Building2, Users, Package, Wallet,
  ArrowUpRight, Activity, Clock3
} from "lucide-react";

const stats = [
  { label: "Organizations", value: "—", icon: Building2, note: "Connected workspaces" },
  { label: "Active Members", value: "—", icon: Users, note: "Across organizations" },
  { label: "Inventory Items", value: "—", icon: Package, note: "Tracked items" },
  { label: "Finance Overview", value: "—", icon: Wallet, note: "Financial summary" }
];

const activities = [
  "Your Vertex One workspace is ready.",
  "Connect the frontend to your backend API.",
  "Configure authentication to enable protected access."
];

export default function Dashboard() {
  return (
    <div className="mx-auto max-w-7xl space-y-8">
      <section>
        <p className="text-sm font-medium text-indigo-600">WORKSPACE OVERVIEW</p>
        <div className="mt-2 flex flex-wrap items-end justify-between gap-3">
          <div>
            <h1 className="text-2xl font-bold tracking-tight text-slate-900 sm:text-3xl">
              Dashboard
            </h1>
            <p className="mt-1 text-sm text-slate-500">
              Welcome to your business management workspace.
            </p>
          </div>
          <span className="rounded-full bg-amber-50 px-3 py-1.5 text-xs font-medium text-amber-700">
            API integration pending
          </span>
        </div>
      </section>

      <section className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {stats.map(({ label, value, icon: Icon, note }) => (
          <div key={label} className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
            <div className="flex items-center justify-between">
              <div className="rounded-lg bg-indigo-50 p-2.5 text-indigo-600">
                <Icon size={20} />
              </div>
              <ArrowUpRight size={17} className="text-slate-400" />
            </div>
            <p className="mt-5 text-sm font-medium text-slate-500">{label}</p>
            <p className="mt-1 text-3xl font-bold text-slate-900">{value}</p>
            <p className="mt-2 text-xs text-slate-400">{note}</p>
          </div>
        ))}
      </section>

      <section className="grid gap-6 lg:grid-cols-3">
        <div className="rounded-xl border border-slate-200 bg-white p-6 lg:col-span-2">
          <div className="flex items-center gap-2">
            <Activity size={19} className="text-indigo-600" />
            <h2 className="font-semibold text-slate-900">Workspace activity</h2>
          </div>
          <div className="mt-6 space-y-5">
            {activities.map((activity, index) => (
              <div key={activity} className="flex gap-3">
                <div className="mt-1 h-2.5 w-2.5 shrink-0 rounded-full bg-indigo-500" />
                <div>
                  <p className="text-sm text-slate-700">{activity}</p>
                  <p className="mt-1 text-xs text-slate-400">
                    {index === 0 ? "Workspace initialized" : "Next steps"}
                  </p>
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="rounded-xl border border-slate-200 bg-white p-6">
          <div className="flex items-center gap-2">
            <Clock3 size={19} className="text-indigo-600" />
            <h2 className="font-semibold text-slate-900">Getting started</h2>
          </div>
          <p className="mt-4 text-sm leading-6 text-slate-500">
            Your frontend foundation is in place. The next stage is connecting
            authentication, organization data, and individual business modules
            to the Spring Boot backend.
          </p>
        </div>
      </section>
    </div>
  );
}
