import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { getRouteApi, useNavigate } from "@tanstack/react-router";
import {
	type PaginationState,
	type SortingState,
	useTable,
} from "@tanstack/react-table";
import { useCallback, useMemo } from "react";
import {
	CustomerOrdersKey,
	fetchCustomerOrders,
} from "../api/customerOrdersService";
import {
	columns,
	DEFAULT_COLUMN_VISIBILITY,
} from "../components/customer-orders-data-table/columns";
import { features } from "../components/customer-orders-data-table/feature";
import {
	type CustomerOrderListQuery,
	type CustomerOrderRow,
	isSortField,
} from "../schemas/customer-order";

type Updater<T> = T | ((old: T) => T);
const resolve = <T>(updater: Updater<T>, old: T): T =>
	typeof updater === "function" ? (updater as (o: T) => T)(old) : updater;

const EMPTY: CustomerOrderRow[] = [];
const routeApi = getRouteApi("/_manage/customer-orders");

export function useCustomerOrdersTable() {
	const query = routeApi.useSearch();
	const navigate = useNavigate({ from: "/customer-orders" });

	const update = useCallback(
		(patch: Partial<CustomerOrderListQuery>) =>
			navigate({ search: (old) => ({ ...old, ...patch }), replace: true }),
		[navigate],
	);

	const setFilters = useCallback(
		(patch: Partial<CustomerOrderListQuery>) => update({ ...patch, page: 0 }),
		[update],
	);

	const result = useQuery({
		queryKey: CustomerOrdersKey(query),
		queryFn: ({ signal }) => fetchCustomerOrders(query, signal),
		placeholderData: keepPreviousData,
	});

	const sorting: SortingState = useMemo(
		() => [{ id: query.sortBy, desc: query.sortDir === "desc" }],
		[query.sortBy, query.sortDir],
	);

	const pagination: PaginationState = useMemo(
		() => ({ pageIndex: query.page, pageSize: query.pageSize }),
		[query.page, query.pageSize],
	);

	const table = useTable({
		features,
		columns,
		data: result.data?.content ?? EMPTY,
		rowCount: result.data?.totalElements,
		manualSorting: true,
		manualPagination: true,
		getRowId: (row) => String(row.id),
		getRowCanExpand: (row) => row.original.items.length > 0,
		initialState: { columnVisibility: DEFAULT_COLUMN_VISIBILITY },
		state: { sorting, pagination },
		onSortingChange: (updater) => {
			// O servidor só ordena por um campo: vale o último clicado. Sem ordenação, volta ao padrão.
			const last = resolve(updater, sorting).at(-1);
			if (!last || !isSortField(last.id))
				return update({ sortBy: "orderAt", sortDir: "desc", page: 0 });
			update({ sortBy: last.id, sortDir: last.desc ? "desc" : "asc", page: 0 });
		},
		onPaginationChange: (updater) => {
			const next = resolve(updater, pagination);
			update({
				page: next.pageSize !== pagination.pageSize ? 0 : next.pageIndex,
				pageSize: next.pageSize,
			});
		},
	});

	return {
		table,
		query,
		setFilters,
		setPage: (page: number) => update({ page }),
		setPageSize: (pageSize: number) => update({ pageSize, page: 0 }),
		...result,
	};
}
