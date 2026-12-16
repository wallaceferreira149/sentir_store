import { createFileRoute } from "@tanstack/react-router";
import { HomeAdmin } from "@/layouts/HomeAdmin";

export const Route = createFileRoute("/")({
	component: HomeAdmin,
});
