'use strict';
// Pure ledger. All monetary values in kopecks, including bonus balances.
function integer(n){if(!Number.isSafeInteger(n)||n<0)throw Error('invalid amount');return n;}
function earned(p){return Math.ceil(integer(p)/2000)*100;}
function limit(p,b){return Math.max(0,Math.min(Math.floor(integer(p)/200)*100,Math.floor(b/100)*100));}
function apply(events,e){
 if(!e||!e.id||!e.guest||!e.terminal)throw Error('missing identity');
 const prior=events.find(x=>x.id===e.id); if(prior){if(JSON.stringify(prior.event)!==JSON.stringify(e))throw Error('id conflict');return events;}
 const rows=events.filter(x=>x.event.guest===e.guest); let delta=0;
 if(e.kind==='create'){if(rows.length)throw Error('guest exists');}
 else {if(!rows.some(x=>x.event.kind==='create'))throw Error('unknown guest');
 if(!e.receipt)throw Error('missing receipt');
 if(events.some(x=>x.event.terminal===e.terminal&&x.event.receipt===e.receipt))throw Error('duplicate receipt');
 if(e.kind==='sale'){const p=integer(e.gross),s=integer(e.spent);if(!p||s%100||s>limit(p,Number.MAX_SAFE_INTEGER))throw Error('invalid sale');delta=s?-s:earned(p);}
 else if(e.kind==='refund'){
 const sale=rows.find(x=>x.event.kind==='sale'&&x.event.terminal===e.originalTerminal&&x.event.receipt===e.originalReceipt);if(!sale)throw Error('original missing');
 const p=sale.event.gross,s=sale.event.spent,r=integer(e.gross);const previous=rows.filter(x=>x.event.kind==='refund'&&x.event.originalTerminal===e.originalTerminal&&x.event.originalReceipt===e.originalReceipt).reduce((a,x)=>a+x.event.gross,0);
 if(!r||previous+r>p)throw Error('invalid refund');
 const cumulative=t=>s?Math.floor(s/100*t/p)*100:earned(p-t)-earned(p);
 delta=cumulative(previous+r)-cumulative(previous);
 }else throw Error('unknown kind');}
 return events.concat([{id:e.id,event:JSON.parse(JSON.stringify(e)),delta}]);
}
function balance(events,guest){return events.filter(x=>x.event.guest===guest).reduce((a,x)=>a+x.delta,0);}
if(typeof module!=='undefined')module.exports={apply,balance,earned,limit};
