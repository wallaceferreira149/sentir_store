import z from "zod";

export const manufacturerSchema = z
	.object({
		id: z.number().int().positive(),
		name: z.string().min(1).max(160),
		phone: z.string().min(1).max(20),
		email: z.email(),
		contactPerson: z.string().min(1).max(160),
		contactPhone: z.string().min(1).max(20),
		defaultMinimumOrderQuantity: z.number().int().positive(),
	})
	.partial();

export type Manufacturer = z.infer<typeof manufacturerSchema>;
