export const idOf=x=>x.id??x._id;
export const money=x=>new Intl.NumberFormat('en-CA',{style:'currency',currency:'CAD'}).format(Number(x)||0);
export const orderTotal=(items,products)=>items.reduce((sum,i)=>sum+Math.round((Number(products.find(p=>String(idOf(p))===String(i.productId))?.price)||0)*100)*Number(i.quantity),0)/100;
export const lowStock=products=>products.filter(p=>p.stock!=null&&Number(p.stock)<=5);
export const matches=(row,q)=>JSON.stringify(row).toLowerCase().includes(q.toLowerCase());
