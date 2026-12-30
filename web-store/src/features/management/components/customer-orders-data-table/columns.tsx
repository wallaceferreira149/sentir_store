import { createColumnHelper } from "@tanstack/react-table";
import { ChevronDown, ChevronRight } from "lucide-react";
import { Button } from "@/components/ui/button";
import { formatCents, formatDate, isPast } from "@/lib/format";
import { cn } from "@/lib/utils";
import { PaymentStatusBadge, SortableHeader } from "../../schemas/cells";
import {
	CHANNEL_LABEL,
	type CustomerOrderRow,
} from "../../schemas/customer-order";
import type { features } from "./feature";

const columnHelper = createColumnHelper<typeof features, CustomerOrderRow>();

export const columns = columnHelper.columns([
	// ------------ Expansor (mostra so itens do pedido) ------------
	columnHelper.display({
		id: "expander",
		header: () => null,
		cell: ({ row }) =>
			row.getCanExpand() ? (
				<Button
					variant="ghost"
					size="icon"
					className="size-8"
					onClick={row.getToggleExpandedHandler()}
					aria-expanded={row.getIsExpanded()}
					aria-label={row.getIsExpanded() ? "Recolher itens" : "Ver itens"}
				>
					{row.getIsExpanded() ? (
						<ChevronDown className="size-4" />
					) : (
						<ChevronRight className="size-4" />
					)}
				</Button>
			) : null,
	}),
	// ------------ Identificação do pedido ------------
	columnHelper.accessor("code", {
		header: ({ column }) => (
			<SortableHeader
				title="Pedido"
				sorted={column.getIsSorted()}
				onToggle={column.getToggleSortingHandler()}
			/>
		),
		cell: (info) => (
			<span className="font-mono font-medium">{info.getValue()}</span>
		),
	}),

	// id = campo de ordenação do servidor (sortBy)
	columnHelper.accessor((row) => row.customer.name, {
		id: "customerName",
		header: ({ column }) => (
			<SortableHeader
				title="Cliente"
				sorted={column.getIsSorted()}
				onToggle={column.getToggleSortingHandler()}
			/>
		),
		cell: ({ row }) => (
			<div className="flex flex-col">
				<span className="font-medium">{row.original.customer.name}</span>
				{row.original.customer.phone && (
					<span className="text-xs text-muted-foreground">
						{row.original.customer.phone}
					</span>
				)}
			</div>
		),
	}),

	// ---------- O que foi pedido ----------
	// columnHelper.display({
	// 	id: "items",
	// 	header: "Peças",
	// 	cell: ({ row }) => (
	// 		<ItemThumbs
	// 			items={row.original.items}
	// 			totalQuantity={row.original.totalQuantity}
	// 		/>
	// 	),
	// }),
	// columnHelper.display({
	// 	id: "statusSummary",
	// 	header: "Situação dos itens",
	// 	cell: ({ row }) => (
	// 		<OrderStatusBadges summary={row.original.statusSummary} />
	// 	),
	// }),

	// ---------- Data ----------
	// columnHelper.accessor("orderedAt", {
	// 	header: ({ column }) => (
	// 		<SortableHeader
	// 			title="Pedido em"
	// 			sorted={column.getIsSorted()}
	// 			onToggle={column.getToggleSortingHandler()}
	// 		/>
	// 	),
	// 	cell: ({ row }) => {
	// 		const value = row.original.nextPromisedAt;
	// 		return (
	// 			<div className="">
	// 				<span className="whitespace-nowrap">
	// 					{formatDate(row.original.orderedAt)}
	// 				</span>
	// 				{!value ? (
	// 					<span className="text-muted-foreground">-</span>
	// 				) : (
	// 					<span
	// 						className={cn(isPast(value) && "font-medium text-destructive")}
	// 					>
	// 						{formatDate(value)}
	// 						{isPast(value) && " (atrasado)"}
	// 					</span>
	// 				)}
	// 			</div>
	// 		);
	// 	},
	// }),
	columnHelper.accessor((row) => row.orderedAt, {
		id: "dates",
		header: ({ column }) => (
			<div className="flex flex-col items-center">
				<span>Pedido em /</span>
				<span>Próx. previsão</span>
			</div>
		),
		cell: ({ row }) => {
			const value = row.original.nextPromisedAt;
			return (
				<div className="flex flex-col items-center">
					<span className="whitespace-nowrap">
						{formatDate(row.original.orderedAt)}
					</span>
					{!value ? (
						<span className="text-muted-foreground">-</span>
					) : (
						<span
							className={cn(isPast(value) && "font-medium text-destructive")}
						>
							{formatDate(value)}
							{isPast(value) && " (atrasado)"}
						</span>
					)}
				</div>
			);
		},
	}),

	// ---------- Prazo ----------
	// columnHelper.accessor("nextPromisedAt", {
	// 	header: ({ column }) => (
	// 		<SortableHeader
	// 			title="Previsão"
	// 			sorted={column.getIsSorted()}
	// 			onToggle={column.getToggleSortingHandler()}
	// 		/>
	// 	),
	// 	cell: (info) => {
	// 		const value = info.getValue();
	// 		if (!value) return <span className="text-muted-foreground">-</span>;
	// 		return (
	// 			<span className={cn(isPast(value) && "font-medium text-destructive")}>
	// 				{formatDate(value)}
	// 				{isPast(value) && " (atrasado)"}
	// 			</span>
	// 		);
	// 	},
	// }),
	// ---------- Dinheiro ----------
	// columnHelper.display({
	// 	id: "",
	// 	header: "Frete",
	// 	cell: (info) => (
	// 		<div className="text-right tabular-nums">
	// 			{formatCents(info.getValue())}
	// 		</div>
	// 	),
	// }),
	// columnHelper.accessor("freightPriceCents", {
	// 	header: ({ column }) => (
	// 		<SortableHeader
	// 			title="Frete"
	// 			align="right"
	// 			sorted={column.getIsSorted()}
	// 			onToggle={column.getToggleSortingHandler()}
	// 		/>
	// 	),
	// 	cell: (info) => (
	// 		<div className="text-right tabular-nums">
	// 			{formatCents(info.getValue())}
	// 		</div>
	// 	),
	// }),

	columnHelper.accessor("totalPriceCents", {
		header: ({ column }) => (
			<SortableHeader
				title="Total"
				align="right"
				sorted={column.getIsSorted()}
				onToggle={column.getToggleSortingHandler()}
			/>
		),
		cell: (info) => (
			<div className="text-right tabular-nums">
				{formatCents(info.getValue())}
			</div>
		),
	}),
	// columnHelper.accessor("outstandingBalanceCents", {
	// 	header: ({ column }) => (
	// 		<SortableHeader
	// 			title="Saldo"
	// 			align="right"
	// 			sorted={column.getIsSorted()}
	// 			onToggle={column.getToggleSortingHandler()}
	// 		/>
	// 	),
	// 	cell: (info) => {
	// 		const cents = info.getValue();
	// 		if (cents === 0)
	// 			return <div className="text-right text-muted-foreground">-</div>;
	// 		if (cents < 0) {
	// 			return (
	// 				<div className="text-right tabular-nums text-emerald-700">
	// 					Crédito {formatCents(-cents)}
	// 				</div>
	// 			);
	// 		}
	// 		return (
	// 			<div className="text-right font-medium tabular-nums text-destructive">
	// 				{formatCents(cents)}
	// 			</div>
	// 		);
	// 	},
	// }),
	columnHelper.accessor("paymentStatus", {
		header: "Pagamento",
		enableSorting: false,
		cell: (info) => <PaymentStatusBadge status={info.getValue()} />,
	}),

	// ---------- Ocultas por padrão ----------
	columnHelper.accessor("channel", {
		header: "Canal",
		enableSorting: false,
		cell: (info) => CHANNEL_LABEL[info.getValue()],
	}),
	columnHelper.accessor("profitCents", {
		header: ({ column }) => (
			<SortableHeader
				title="Lucro"
				align="right"
				sorted={column.getIsSorted()}
				onToggle={column.getToggleSortingHandler()}
			/>
		),
		cell: (info) => (
			<div className="text-right tabular-nums">
				{formatCents(info.getValue())}
			</div>
		),
	}),
	columnHelper.accessor("notes", {
		header: "Observações",
		enableSorting: false,
		cell: (info) => (
			<span
				className="block max-w-56 truncate text-muted-foreground"
				title={info.getValue() ?? undefined}
			>
				{info.getValue() ?? "-"}
			</span>
		),
	}),
]);

export const DEFAULT_COLUMN_VISIBILITY = {
	channel: false,
	profitInCents: false,
	notes: false,
};
