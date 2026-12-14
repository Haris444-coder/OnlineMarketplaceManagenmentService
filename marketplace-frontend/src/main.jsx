import React, { useState, useEffect } from 'react';
import { createRoot } from 'react-dom/client';
import {
    BrowserRouter,
    Routes,
    Route,
    NavLink
} from 'react-router-dom';

import { api } from './api';

import {
    idOf,
    money,
    orderTotal,
    lowStock,
    matches,
    customerName,
    ORDER_STATUSES
} from './model';

import './style.css';

const resources = [
    'sellers',
    'products',
    'customers',
    'orders'
];

const cap = s => s[0].toUpperCase() + s.slice(1);

const schemas = {
    sellers: [
        ['name'],
        ['email', 'email'],
        ['phone', 'tel'],
        ['businessName'],
        ['businessAddress']
    ],

    customers: [
        ['firstName'],
        ['lastName'],
        ['email', 'email'],
        ['phone', 'tel'],
        ['address'],
        ['city']
    ],

    products: [
        ['name'],
        ['description'],
        ['category'],
        ['price', 'number'],
        ['stock', 'number'],
        ['sellerId', 'seller']
    ]
};

// Main application
function App() {
    const [data, setData] = useState(
        Object.fromEntries(resources.map(r => [r, []]))
    );

    const [error, setError] = useState('');
    const [loading, setLoading] = useState(true);

    async function refresh() {
        setLoading(true);
        setError('');

        const results = await Promise.allSettled(
            resources.map(r => api.list(r))
        );

        setData(old => ({
            ...old,
            ...Object.fromEntries(
                results.flatMap((x, i) =>
                    x.status === 'fulfilled' &&
                    Array.isArray(x.value)
                        ? [[resources[i], x.value]]
                        : []
                )
            )
        }));

        setError(
            results.flatMap((x, i) =>
                x.status === 'rejected'
                    ? [resources[i] + ': ' + x.reason.message]
                    : !Array.isArray(x.value)
                    ? [resources[i] + ': expected JSON array']
                    : []
            ).join(' · ')
        );

        setLoading(false);
    }

    useEffect(() => {
        refresh();
    }, []);

    return (
        <>
            <aside>
                <h2>MarketDesk</h2>
                <small>MARKETPLACE MANAGEMENT</small>

                {['dashboard', ...resources].map(r => (
                    <NavLink
                        key={r}
                        to={r === 'dashboard' ? '/' : '/' + r}
                        end
                    >
                        {cap(r)}
                    </NavLink>
                ))}
            </aside>

            <main>
                <header>
                    <span>Management workspace</span>

                    <button onClick={refresh}>
                        Refresh data
                    </button>
                </header>

                {loading && (
                    <p role="status">
                        Loading marketplace data…
                    </p>
                )}

                {error && (
                    <p role="alert" className="error">
                        {error}
                    </p>
                )}

                <Routes>
                    <Route
                        path="/"
                        element={<Dashboard data={data} />}
                    />

                    {resources.slice(0, 3).map(r => (
                        <Route
                            key={r}
                            path={'/' + r}
                            element={
                                <Crud
                                    key={r}
                                    resource={r}
                                    data={data}
                                    refresh={refresh}
                                />
                            }
                        />
                    ))}

                    <Route
                        path="/orders"
                        element={
                            <Orders
                                data={data}
                                refresh={refresh}
                            />
                        }
                    />
                </Routes>
            </main>
        </>
    );
}

// Dashboard and inventory analytics
function Dashboard({ data }) {
    const low = lowStock(data.products);

    const revenue = data.orders
        .filter(o => o.status === 'DELIVERED')
        .reduce(
            (s, o) =>
                s + Number(o.totalAmount ?? o.total ?? 0),
            0
        );

    return (
        <>
            <h1>Overview</h1>

            <p>Marketplace activity and inventory insights.</p>

            <div className="cards">
                {resources.map(r => (
                    <article key={r}>
                        <small>{cap(r)}</small>
                        <strong>{data[r].length}</strong>
                    </article>
                ))}

                <article>
                    <small>Delivered order value</small>
                    <strong>{money(revenue)}</strong>
                </article>

                <article>
                    <small>Low stock (≤5)</small>
                    <strong>{low.length}</strong>
                </article>
            </div>

            <section>
                <h2>Inventory alerts</h2>

                {low.length ? (
                    low.map(p => (
                        <p key={idOf(p)}>
                            {p.name} — {p.stock} remaining
                        </p>
                    ))
                ) : (
                    <p>No low-stock products in loaded data.</p>
                )}
            </section>

            <section>
                <h2>Order status overview</h2>

                {Object.entries(
                    data.orders.reduce((a, o) => {
                        const status = o.status ?? 'Unknown';

                        a[status] = (a[status] || 0) + 1;

                        return a;
                    }, {})
                ).map(([s, n]) => (
                    <p key={s}>
                        {s}{' '}

                        <progress
                            value={n}
                            max={data.orders.length}
                        />

                        {' '}{n}
                    </p>
                ))}
            </section>
        </>
    );
}

// Seller, product and customer management
function Crud({ resource: r, data, refresh }) {
    const fields = schemas[r];

    const blank = () =>
        Object.fromEntries(
            fields.map(([k]) => [k, ''])
        );

    const [form, setForm] = useState(blank);
    const [editing, setEditing] = useState(null);
    const [q, setQ] = useState('');
    const [category, setCategory] = useState('');
    const [seller, setSeller] = useState('');
    const [msg, setMsg] = useState('');
    const [busy, setBusy] = useState(false);

    async function act(fn) {
        setBusy(true);
        setMsg('');

        try {
            await fn();
            await refresh();

            setMsg('Saved successfully.');
        } catch (e) {
            setMsg(e.message);
        } finally {
            setBusy(false);
        }
    }

    const rows = data[r].filter(x =>
        matches(x, q) &&
        (!category || x.category === category) &&
        (!seller || String(x.sellerId) === seller)
    );

    return (
        <>
            <h1>{cap(r)}</h1>

            <section>
                <h2>
                    {editing !== null ? 'Edit' : 'Add'}{' '}
                    {r.slice(0, -1)}
                </h2>

                <form
                    onSubmit={e => {
                        e.preventDefault();

                        act(async () => {
                            const payload = { ...form };

                            fields.forEach(([k, t]) => {
                                if (t === 'number') {
                                    payload[k] = Number(payload[k]);
                                }
                            });

                            await (
                                editing !== null
                                    ? api.update(r, editing, payload)
                                    : api.create(r, payload)
                            );

                            setEditing(null);
                            setForm(blank());
                        });
                    }}
                >
                    {fields.map(([k, t = 'text']) => (
                        <label key={k}>
                            {cap(k)}

                            {t === 'seller' ? (
                                <select
                                    required
                                    value={form[k]}
                                    onChange={e =>
                                        setForm({
                                            ...form,
                                            [k]: e.target.value
                                        })
                                    }
                                >
                                    <option value="">
                                        Select seller
                                    </option>

                                    {data.sellers.map(s => (
                                        <option
                                            key={idOf(s)}
                                            value={idOf(s)}
                                        >
                                            {s.businessName || s.name}
                                        </option>
                                    ))}
                                </select>
                            ) : (
                                <input
                                    required
                                    type={t}
                                    min={
                                        t === 'number'
                                            ? 0
                                            : undefined
                                    }
                                    step={
                                        k === 'price'
                                            ? '0.01'
                                            : t === 'number'
                                            ? 1
                                            : undefined
                                    }
                                    value={form[k]}
                                    onChange={e =>
                                        setForm({
                                            ...form,
                                            [k]: e.target.value
                                        })
                                    }
                                />
                            )}
                        </label>
                    ))}

                    <button disabled={busy}>
                        Save
                    </button>

                    <button
                        type="button"
                        onClick={() => {
                            setEditing(null);
                            setForm(blank());
                        }}
                    >
                        Reset
                    </button>
                </form>

                <p role="status">{msg}</p>
            </section>

            <section>
                <h2>Manage {r}</h2>

                <input
                    aria-label="Search"
                    placeholder={'Search ' + r}
                    value={q}
                    onChange={e => setQ(e.target.value)}
                />

                {r === 'products' && (
                    <>
                        <select
                            aria-label="Category"
                            value={category}
                            onChange={e =>
                                setCategory(e.target.value)
                            }
                        >
                            <option value="">
                                All categories
                            </option>

                            {[
                                ...new Set(
                                    data.products
                                        .map(p => p.category)
                                        .filter(Boolean)
                                )
                            ].map(c => (
                                <option key={c}>
                                    {c}
                                </option>
                            ))}
                        </select>

                        <select
                            aria-label="Seller"
                            value={seller}
                            onChange={e =>
                                setSeller(e.target.value)
                            }
                        >
                            <option value="">
                                All sellers
                            </option>

                            {data.sellers.map(s => (
                                <option
                                    key={idOf(s)}
                                    value={idOf(s)}
                                >
                                    {s.businessName || s.name}
                                </option>
                            ))}
                        </select>
                    </>
                )}

                <div className="table">
                    <table>
                        <thead>
                            <tr>
                                {fields.map(([k]) => (
                                    <th key={k}>
                                        {cap(k)}
                                    </th>
                                ))}

                                <th>Actions</th>
                            </tr>
                        </thead>

                        <tbody>
                            {rows.map(x => (
                                <tr key={idOf(x)}>
                                    {fields.map(([k]) => (
                                        <td key={k}>
                                            {k === 'price'
                                                ? money(x[k])
                                                : String(x[k] ?? '')}
                                        </td>
                                    ))}

                                    <td>
                                        <button
                                            onClick={() => {
                                                setEditing(idOf(x));

                                                setForm(
                                                    Object.fromEntries(
                                                        fields.map(([k]) => [
                                                            k,
                                                            x[k] ?? ''
                                                        ])
                                                    )
                                                );
                                            }}
                                        >
                                            Edit
                                        </button>

                                        {' '}

                                        <button
                                            disabled={busy}
                                            className="danger"
                                            onClick={() => {
                                                if (
                                                    confirm(
                                                        'Delete this record?'
                                                    )
                                                ) {
                                                    act(() =>
                                                        api.remove(
                                                            r,
                                                            idOf(x)
                                                        )
                                                    );
                                                }
                                            }}
                                        >
                                            Delete
                                        </button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>

                    {!rows.length && (
                        <p>No matching records.</p>
                    )}
                </div>
            </section>
        </>
    );
}

// Order management
function Orders({ data, refresh }) {
    const empty = () => [
        { productId: '', quantity: 1 }
    ];

    const [customerId, C] = useState('');
    const [items, I] = useState(empty);
    const [history, H] = useState('');
    const [editing, E] = useState(null);
    const [msg, M] = useState('');
    const [busy, B] = useState(false);

    async function act(fn) {
        B(true);
        M('');

        try {
            await fn();
            await refresh();

            M('Operation successful.');
        } catch (e) {
            M(e.message);
        } finally {
            B(false);
        }
    }

    return (
        <>
            <h1>Orders</h1>

            <section>
                <h2>
                    {editing === null
                        ? 'Create order'
                        : 'Edit order'}
                </h2>

                <form
                    onSubmit={e => {
                        e.preventDefault();

                        act(async () => {
                            if (
                                new Set(
                                    items.map(i => i.productId)
                                ).size !== items.length
                            ) {
                                throw Error(
                                    'Choose each product only once.'
                                );
                            }

                            const payload = {
                                customerId,

                                items: items.map(i => ({
                                    productId: i.productId,
                                    quantity: Number(i.quantity)
                                }))
                            };

                            await (
                                editing === null
                                    ? api.create('orders', payload)
                                    : api.update(
                                        'orders',
                                        editing,
                                        payload
                                    )
                            );

                            E(null);
                            C('');
                            I(empty());
                        });
                    }}
                >
                    <label>
                        Customer

                        <select
                            required
                            value={customerId}
                            onChange={e => C(e.target.value)}
                        >
                            <option value="">
                                Select customer
                            </option>

                            {data.customers.map(c => (
                                <option
                                    key={idOf(c)}
                                    value={idOf(c)}
                                >
                                    {customerName(c)}
                                </option>
                            ))}
                        </select>
                    </label>

                    {items.map((item, j) => (
                        <div className="line" key={j}>
                            <label>
                                Product

                                <select
                                    required
                                    value={item.productId}
                                    onChange={e =>
                                        I(
                                            items.map((v, k) =>
                                                k === j
                                                    ? {
                                                        ...v,
                                                        productId:
                                                            e.target.value
                                                    }
                                                    : v
                                            )
                                        )
                                    }
                                >
                                    <option value="">
                                        Select product
                                    </option>

                                    {data.products.map(p => (
                                        <option
                                            key={idOf(p)}
                                            value={idOf(p)}
                                        >
                                            {p.name} — {money(p.price)}
                                        </option>
                                    ))}
                                </select>
                            </label>

                            <label>
                                Quantity

                                <input
                                    required
                                    type="number"
                                    min="1"
                                    step="1"
                                    value={item.quantity}
                                    onChange={e =>
                                        I(
                                            items.map((v, k) =>
                                                k === j
                                                    ? {
                                                        ...v,
                                                        quantity:
                                                            e.target.value
                                                    }
                                                    : v
                                            )
                                        )
                                    }
                                />
                            </label>

                            <button
                                type="button"
                                disabled={items.length === 1}
                                onClick={() =>
                                    I(
                                        items.filter(
                                            (_, k) => k !== j
                                        )
                                    )
                                }
                            >
                                Remove
                            </button>
                        </div>
                    ))}

                    <button
                        type="button"
                        onClick={() =>
                            I([
                                ...items,
                                {
                                    productId: '',
                                    quantity: 1
                                }
                            ])
                        }
                    >
                        Add item
                    </button>

                    <p>
                        Estimated total:{' '}

                        <b>
                            {money(
                                orderTotal(items, data.products)
                            )}
                        </b>
                    </p>

                    <button disabled={busy}>
                        Save order
                    </button>

                    <button
                        type="button"
                        onClick={() => {
                            E(null);
                            C('');
                            I(empty());
                        }}
                    >
                        Reset
                    </button>
                </form>

                <p role="status">{msg}</p>
            </section>

            <section>
                <h2>Order history</h2>

                <select
                    aria-label="Customer history"
                    value={history}
                    onChange={e => H(e.target.value)}
                >
                    <option value="">
                        All customers
                    </option>

                    {data.customers.map(c => (
                        <option
                            key={idOf(c)}
                            value={idOf(c)}
                        >
                            {customerName(c)}
                        </option>
                    ))}
                </select>

                <div className="table">
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Customer</th>
                                <th>Total</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>

                        <tbody>
                            {data.orders
                                .filter(
                                    o =>
                                        !history ||
                                        String(o.customerId) === history
                                )
                                .map(o => (
                                    <tr key={idOf(o)}>
                                        <td>{idOf(o)}</td>

                                        <td>
                                            {customerName(
                                                data.customers.find(
                                                    c =>
                                                        String(idOf(c)) ===
                                                        String(o.customerId)
                                                )
                                            ) || o.customerId}
                                        </td>

                                        <td>
                                            {money(
                                                o.totalAmount ?? o.total
                                            )}
                                        </td>

                                        <td>{o.status}</td>

                                        <td>
                                            <select
                                                aria-label="Change status"
                                                disabled={busy}
                                                value=""
                                                onChange={e => {
                                                    if (e.target.value) {
                                                        act(() =>
                                                            api.status(
                                                                idOf(o),
                                                                e.target.value
                                                            )
                                                        );
                                                    }
                                                }}
                                            >
                                                <option value="">
                                                    Change status
                                                </option>

                                                {ORDER_STATUSES.map(s => (
                                                    <option
                                                        key={s}
                                                        value={s}
                                                    >
                                                        {s}
                                                    </option>
                                                ))}
                                            </select>

                                            <button
                                                onClick={() => {
                                                    E(idOf(o));
                                                    C(o.customerId ?? '');

                                                    I(
                                                        o.items?.length
                                                            ? o.items.map(i => ({
                                                                productId:
                                                                    i.productId,
                                                                quantity:
                                                                    i.quantity
                                                            }))
                                                            : empty()
                                                    );
                                                }}
                                            >
                                                Edit
                                            </button>

                                            <button
                                                disabled={
                                                    busy ||
                                                    o.status === 'CANCELLED'
                                                }
                                                onClick={() => {
                                                    if (
                                                        confirm(
                                                            'Cancel order?'
                                                        )
                                                    ) {
                                                        act(() =>
                                                            api.cancel(idOf(o))
                                                        );
                                                    }
                                                }}
                                            >
                                                Cancel
                                            </button>

                                            <button
                                                className="danger"
                                                disabled={busy}
                                                onClick={() => {
                                                    if (
                                                        confirm(
                                                            'Delete order?'
                                                        )
                                                    ) {
                                                        act(() =>
                                                            api.remove(
                                                                'orders',
                                                                idOf(o)
                                                            )
                                                        );
                                                    }
                                                }}
                                            >
                                                Delete
                                            </button>
                                        </td>
                                    </tr>
                                ))}
                        </tbody>
                    </table>
                </div>
            </section>
        </>
    );
}

// Render application
createRoot(document.getElementById('root')).render(
    <BrowserRouter>
        <App />
    </BrowserRouter>
);