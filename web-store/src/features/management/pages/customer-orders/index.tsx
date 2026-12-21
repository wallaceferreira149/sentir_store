import { CustomerOrdersTable } from "../../components/customer-orders-data-table/customer-orders-table";

export function CustomerOrdersPage() {
	return (
		<div className="container space-y-6 py-6">
			<div className="">
				<h1 className="text-2xl font-semibold tracking-tight">
					Pedidos dos clientes
				</h1>
				<p className="text-sm text-muted-foreground">
					Acompanhe o cada cliente pediu e em que etapa está.
				</p>
			</div>
			<CustomerOrdersTable />
		</div>
	);
}
