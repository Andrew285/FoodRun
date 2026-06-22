import { Request, Response } from 'express';
import { prisma } from '../lib/prisma';

export const createOrder = async (req: Request, res: Response) => {
    try {

        const userId = (req as any).userId;
        const { restaurantId, address, latitude, longitude, items } = req.body;

        if (!restaurantId || !address || !latitude || !longitude || items.length == 0) {
            return res.status(400).json({ error: "Missed parameters" });
        }

        const menuItemsIds = items.map((i: any) => i.menuItemId)
        const menuItems = await prisma.menuItem.findMany({
            where: { id: { in: menuItemsIds }, restaurantId }
        });

        console.log('menuItemsIds:', menuItemsIds);
        console.log('menuItems from DB:', menuItems);
        console.log('items from body:', items);

        if (menuItems.length !== items.length) {
            return res.status(400).json({ error: `Some items don't belong to the restaurant` });
        }

        const totalPrice = items.reduce((sum: number, item: any) => {
            const menuItem = menuItems.find(m => m.id === item.menuItemId);
            return sum + (menuItem!.price * item.quantity);
        }, 0);

        const DELIVERY_FEE = 50;

        const order = await prisma.order.create({
            data: {
                userId,
                restaurantId,
                address,
                latitude: latitude ?? 0,
                longitude: longitude ?? 0,
                totalPrice: totalPrice + DELIVERY_FEE,
                status: 'PENDING',
                items: {
                    create: items.map((item: any) => {
                        const menuItem = menuItems.find(m => m.id === item.menuItemId);
                        return {
                            menuItemId: item.menuItemId,
                            quantity: item.quantity,
                            price: menuItem!.price
                        };
                    })
                }
            },
            include: { items: true }
        });

        scheduleStatusProgression(order.id);

        res.status(201).json(order);

    } catch(error) {
        console.error('Create order error:', error);
        res.status(400).json({ error: 'Failed to create order' });
    }
};

const scheduleStatusProgression = (orderId: string) => {
    const progression = [
        { status: 'PREPARING', delay: 60_000 },
        { status: 'ON_THE_WAY', delay: 120_000 },
        { status: 'DELIVERED', delay: 180_000 },
    ];

    progression.forEach(({ status, delay }) => {
        setTimeout(async () => {
            try {
                const order = await prisma.order.findUnique({ where: { id: orderId } });
                if (order?.status === 'CANCELLED') return;

                await prisma.order.update({
                    where: { id: orderId },
                    data: { status: status as any }
                });
                console.log(`Order ${orderId} → ${status}`);
            } catch (error) {
                console.error(`Status update error for ${orderId}:`, error);
            }
        }, delay);
    });
};

// GET /orders/:id
export const getOrderById = async (req: Request, res: Response) => {
    try {
        const userId = (req as any).userId;
        const { id } = req.params;

        const order = await prisma.order.findFirst({
            where: { 
                id: id as string, 
                userId: userId as string 
            },  // userId so user can't see other orders
            include: {
                items: {
                    include: { menuItem: true }
                },
                restaurant: true
            }
        });

        if (!order) {
            return res.status(404).json({ error: 'Замовлення не знайдено' });
        }

        res.json(order);
    } catch (error) {
        console.error('Get order error:', error);
        res.status(500).json({ error: 'Помилка отримання замовлення' });
    }
};

// GET /orders
export const getUserOrders = async (req: Request, res: Response) => {
    try {
        const userId = (req as any).userId;

        const orders = await prisma.order.findMany({
            where: { userId },
            include: {
                restaurant: { select: { name: true, imageUrl: true } },
                items: { include: { menuItem: { select: { name: true } } } }
            },
            orderBy: { createdAt: 'desc' }
        });

        res.json(orders);
    } catch (error) {
        console.error('Get orders error:', error);
        res.status(500).json({ error: 'Помилка отримання замовлень' });
    }
};