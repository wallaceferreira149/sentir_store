import { createFileRoute } from "@tanstack/react-router";
import { ClientesPage } from "@/features/clientes/clientes-page";

export const Route = createFileRoute("/_manage/customers")({
	component: ClientesPage,
});
