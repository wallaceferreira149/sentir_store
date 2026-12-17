import { createFileRoute } from "@tanstack/react-router";
import { ManagementLayout } from "@/layouts/management/layout";

export const Route = createFileRoute("/_manage")({
	component: ManagementLayout,
});
