import { Fragment } from "react/jsx-runtime";
import { Button } from "@/components/ui/button";
import {
	Select,
	SelectContent,
	SelectItem,
	SelectTrigger,
	SelectValue,
} from "@/components/ui/select";
import {
	Table,
	TableBody,
	TableCell,
	TableHead,
	TableHeader,
	TableRow,
} from "@/components/ui/table";
import { cn } from "@/lib/utils";
import { useCustomerOrdersTable } from "../../hooks/use-customer-orders-table";
import {
	type CustomerOrderRow,
	ORDER_ITEM_STATUS_LABEL,
} from "../../schemas/customer-order";

function OrderItemsPreview({ order }: { order: CustomerOrderRow }) {
	return (
		<ul className="space-y-1 text-sm">
			{order.items.map((item) => (
				<li key={item.id} className="flex gap-3">
					<span className="font-medium">{item.productName}</span>
					<span className="text-muted-foreground">
						{item.color} · {item.size} · {item.quantity}x
					</span>
					<span className="">{ORDER_ITEM_STATUS_LABEL[item.status]}</span>
				</li>
			))}
		</ul>
	);
}

export function CustomerOrdersTable() {
	const {
		table,
		query,
		data,
		isPending,
		isFetching,
		isError,
		error,
		refetch,
		setPage,
		setPageSize,
	} = useCustomerOrdersTable();

	const rows = table.getRowModel().rows;
	const colSpan = table.getVisibleLeafColumns().length;
	const total = data?.totalElements ?? 0;
	const totalPages = data?.totalPages ?? 0;
	const from = total === 0 ? 0 : query.page * query.pageSize + 1;
	const to = Math.min((query.page + 1) * query.pageSize, total);

	console.log({ data, error, isPending, isError });

	return (
		<div className="space-y-4">
			{/* Próxima etapa: barra de filtros e menu de colunas */}

			<div
				className={cn(
					"rounded-md border transition-opacity",
					isFetching && !isPending && "opacity-60",
				)}
			>
				<Table>
					<TableHeader>
						{table.getHeaderGroups().map((headerGroup) => (
							<TableRow key={headerGroup.id}>
								{headerGroup.headers.map((header) => (
									<TableHead key={header.id} colSpan={header.colSpan}>
										{header.isPlaceholder ? null : (
											<table.FlexRender header={header} />
										)}
									</TableHead>
								))}
							</TableRow>
						))}
					</TableHeader>
					<TableBody>
						{isPending ? (
							<TableRow>
								<TableCell
									colSpan={colSpan}
									className="h-24 text-center text-muted-foreground "
								>
									Carregando pedidos...
								</TableCell>
							</TableRow>
						) : isError ? (
							<TableRow>
								<TableCell colSpan={colSpan} className="h-24 text-center">
									<p className="mb-2 text-destructive">{error.message}</p>
									<Button variant="outline" size="sm" onClick={() => refetch()}>
										Tentar novamente
									</Button>
								</TableCell>
							</TableRow>
						) : rows.length === 0 ? (
							<TableRow>
								<TableCell
									colSpan={colSpan}
									className="h-24 text-center text-muted-foreground "
								>
									Nenhum pedido encontrado com os filtros atuais.
								</TableCell>
							</TableRow>
						) : (
							rows.map((row) => (
								<Fragment key={row.id}>
									<TableRow
										data-state={row.getIsExpanded() ? "seletected" : undefined}
									>
										{row.getVisibleCells().map((cell) => (
											<TableCell key={cell.id}>
												<table.FlexRender cell={cell} />
											</TableCell>
										))}
									</TableRow>
									{row.getIsExpanded() && (
										<TableRow className="bg-muted/40 hover:bg-muted/40">
											<TableCell colSpan={colSpan} className="py-3 pl-14">
												<OrderItemsPreview order={row.original} />
											</TableCell>
										</TableRow>
									)}
								</Fragment>
							))
						)}
					</TableBody>
				</Table>
			</div>

			<div className="flex items-center justify-between gap-4 text-sm">
				<span className="text-muted-foreground">
					{from}-{to} de {total} pedidos
				</span>
				<div className="flex items-center gap-2">
					<Select
						value={String(query.pageSize)}
						onValueChange={(v) => setPageSize(Number(v))}
					>
						<SelectTrigger className="h-8 w-[110px]">
							<SelectValue />
						</SelectTrigger>
						<SelectContent>
							{[10, 20, 50].map((n) => (
								<SelectItem key={n} value={String(n)}>
									{n} por página
								</SelectItem>
							))}
						</SelectContent>
					</Select>
					<Button
						variant="outline"
						size="sm"
						disabled={query.page === 0}
						onClick={() => setPage(query.page - 1)}
					>
						Anterior
					</Button>
					<Button
						variant="outline"
						size="sm"
						disabled={query.page + 1 >= totalPages}
						onClick={() => setPage(query.page + 1)}
					>
						Próxima
					</Button>
				</div>
			</div>
		</div>
	);
}
