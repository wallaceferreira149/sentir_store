import { cn } from "cn";
import { ArrowDown, ArrowUp, ArrowUpDown, ImageOff } from "lucide-react";
import type { MouseEventHandler } from "react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
	type CustomerOrderItemRow,
	type CustomerOrderRow,
	ORDER_ITEM_STATUS_LABEL,
	ORDER_ITEMS_STATUS,
	type OrderItemsStatus,
	PAYMENT_STATUS_LABEL,
	type PaymentStatus,
} from "./customer-order";

type SortableHeaderProps = {
	title: string;
	sorted: false | "asc" | "desc";
	onToggle: MouseEventHandler | undefined;
	align?: "left" | "right";
};

export function SortableHeader({
	title,
	sorted,
	onToggle,
	align = "left",
}: SortableHeaderProps) {
	const Icon =
		sorted === "asc" ? ArrowUp : sorted === "desc" ? ArrowDown : ArrowUpDown; // opcional: neutro quando não ordenado
	return (
		<Button
			variant="ghost"
			size="sm"
			onClick={onToggle}
			className={cn("-mx-2 h-8 px-2", align === "right" && "ml-auto flex")}
		>
			{title}
			<Icon className={cn("ml-1.5 h-4 w-4", !sorted && "opacity-40")} />{" "}
		</Button>
	);
}
// ---------- Status dos items ----------

export const ITEM_STATUS_CLASS: Record<OrderItemsStatus, string> = {
	DRAFT: "bg-muted text-muted-foreground",
	CONFIRMED: "bg-blue-100 text-blue-800 dark:bg-blue-950 dark:text-blue-300",
	ORDERED:
		"bg-indigo-100 text-indigo-800 dark:bg-indigo-950 dark:text-indigo-300",
	SHIPPED: "bg-amber-100 text-amber-800 dark:bg-amber-950 dark:text-amber-300",
	RECEIVED:
		"bg-teal-100 text-teal-800 dark:bg-teal-950 dark:text-teal-300 font-semibold",
	READY_TO_DELIVERY:
		"bg-purple-100 text-purple-800 dark:bg-purple-950 dark:text-purple-300",
	DELIVERED:
		"bg-emerald-100 text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300 font-semibold",
	RETURNED:
		"bg-orange-100 text-orange-800 dark:bg-orange-950 dark:text-orange-300",
	CANCELLED: "bg-red-100 text-red-800 dark:bg-red-950 dark:text-red-300",
};

export function OrderStatusBadges({
	summary,
}: {
	summary: CustomerOrderRow["statusSummary"];
}) {
	return (
		<div className="flex flex-wrap gap-1">
			{ORDER_ITEMS_STATUS.map((status) => {
				const count = summary[status];
				if (!count) return null;
				return (
					<Badge
						key={status}
						variant="outline"
						className={cn("border-transparent", ITEM_STATUS_CLASS)}
					>
						{count} {ORDER_ITEM_STATUS_LABEL[status]}
					</Badge>
				);
			})}
		</div>
	);
}

// ---------- Pagamento ----------
const PAYMENT_STATUS_CLASS: Record<PaymentStatus, string> = {
	NOT_DUE: "bg-muted text-muted-foreground",
	PENDING: "bg-red-100 text-red-800 dark:bg-red-950 dark:text-red-300",
	PARTIAL: "bg-amber-100 text-amber-800 dark:bg-amber-950 dark:text-amber-300",
	SETTLED:
		"bg-emerald-100 text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300 font-semibold",
};

export function PaymentStatusBadge({ status }: { status: PaymentStatus }) {
	return (
		<Badge
			variant="outline"
			className={cn("border-transparent", PAYMENT_STATUS_CLASS[status])}
		>
			{PAYMENT_STATUS_LABEL[status]}
		</Badge>
	);
}

// ---------- Miniatura das peças ----------
function itemLabel(i: CustomerOrderItemRow) {
	return `${i.productName} - ${i.color} - ${i.size} x ${i.quantity}`;
}

export function ItemThumbs({
	items,
	totalQuantity,
}: {
	items: CustomerOrderItemRow[];
	totalQuantity: number;
}) {
	const active = items.filter((i) => i.status !== "CANCELLED");
	const distinct = [...new Map(active.map((i) => [i.productId, i])).values()];
	const shown = distinct.slice(0, 4);
	const extra = distinct.length - shown.length;

	return (
		<div className="flex items-center gap-3">
			<div className="flex -space-x-2">
				{shown.map((item) =>
					item.photoUrl ? (
						<img
							key={item.productId}
							src={item.photoUrl}
							alt={item.productName}
							title={itemLabel(item)}
							loading="lazy"
							className="size-9 rounded-md border-2 border-background bg-muted object-cover"
						/>
					) : (
						<div
							key={item.productId}
							title={itemLabel(item)}
							className="flex size-9 items-center justify-center rounded-md border-2 border-background bg-muted"
						>
							<ImageOff className="size-4 text-muted-foreground" />
						</div>
					),
				)}
				{extra > 0 && (
					<span className="flex size-9 items-center justify-center rounded-md border-2 border-background bg-muted text-xs font-medium">
						+{extra}
					</span>
				)}
			</div>
			<span className="whitespace-nowrap text-xs text-muted-foreground">
				{totalQuantity} {totalQuantity === 1 ? "peça" : "peças"}
			</span>
		</div>
	);
}
