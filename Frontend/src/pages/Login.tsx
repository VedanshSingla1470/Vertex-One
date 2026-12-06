import { Link } from "react-router-dom";
import { Layers } from "lucide-react";

export default function Login() {
  return (
    <div className="flex min-h-screen items-center justify-center bg-slate-50 px-4">
      <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
        <div className="mb-8 flex items-center gap-3">
          <div className="rounded-xl bg-indigo-600 p-3 text-white">
            <Layers size={23} />
          </div>
          <span className="text-xl font-bold text-slate-900">Vertex One</span>
        </div>

        <h1 className="text-2xl font-bold text-slate-900">Welcome back</h1>
        <p className="mt-2 text-sm text-slate-500">
          The login interface is ready. Authentication will be connected after
          we align it with the backend security API.
        </p>

        <div className="mt-6 rounded-lg bg-amber-50 p-4 text-sm text-amber-800">
          Authentication integration is not enabled yet.
        </div>

        <Link
          to="/"
          className="mt-6 block rounded-lg bg-indigo-600 px-4 py-3 text-center text-sm font-semibold text-white hover:bg-indigo-700"
        >
          Open workspace preview
        </Link>
      </div>
    </div>
  );
}
