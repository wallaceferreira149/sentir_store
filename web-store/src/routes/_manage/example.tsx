import { createFileRoute } from "@tanstack/react-router";
import { ExamplePage } from "@/features/management/pages/example";

export const Route = createFileRoute("/_manage/example")({
	component: ExamplePage,
});
