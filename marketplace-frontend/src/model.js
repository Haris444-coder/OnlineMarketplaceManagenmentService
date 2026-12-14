export const idOf = x => x.id ?? x._id;

export const money = x =>
    new Intl.NumberFormat('en-CA', {
        style: 'currency',
        currency: 'CAD'
    }).format(Number(x) || 0);

export const orderTotal = (items, products) =>
    items.reduce((sum, i) => {
        const product = products.find(
            p => String(idOf(p)) === String(i.productId)
        );

        const price = Number(product?.price) || 0;

        return sum +
            Math.round(price * 100) * Number(i.quantity);
    }, 0) / 100;

export const lowStock = products =>
    products.filter(
        p => p.stock != null && Number(p.stock) <= 5
    );

export const matches = (row, q) =>
    JSON.stringify(row)
        .toLowerCase()
        .includes(q.toLowerCase());

export const customerName = c =>
    [c?.firstName, c?.lastName]
        .filter(Boolean)
        .join(' ') || c?.name || '';

export const ORDER_STATUSES = [
    'PLACED',
    'PROCESSING',
    'SHIPPED',
    'DELIVERED',
    'CANCELLED'
];