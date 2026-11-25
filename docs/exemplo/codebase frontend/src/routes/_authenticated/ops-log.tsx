import { createFileRoute } from '@tanstack/react-router'

export const Route = createFileRoute('/_authenticated/ops-log')({
  component: RouteComponent,
})

function RouteComponent() {
  return <div>Hello "/_authenticated/ops-log"!</div>
}
