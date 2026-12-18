import z from "zod";

export const garmentSchema = z
	.object({
		id: z.number().int().positive(),
		code: z.string().min(1).max(20),
		color: z.string().min(1).max(60),
		size: z.string().min(1).max(20),
		cost: z.number().positive(),
	})
	.partial();

export type Garment = z.infer<typeof garmentSchema>;
