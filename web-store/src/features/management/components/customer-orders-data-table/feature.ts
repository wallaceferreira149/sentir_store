import {
	columnVisibilityFeature,
	createExpandedRowModel,
	rowExpandingFeature,
	rowPaginationFeature,
	rowSortingFeature,
	tableFeatures,
} from "@tanstack/react-table";

export const features = tableFeatures({
	rowSortingFeature,
	rowExpandingFeature,
	rowPaginationFeature,
	columnVisibilityFeature,
	expandedRowModel: createExpandedRowModel(),
});
