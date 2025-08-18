const { useEffect, useState } = React;

function App() {
  const [accounts, setAccounts] = useState([]);
  const [error, setError] = useState(null);

  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');

  const [depositAccountId, setDepositAccountId] = useState(null);
  const [depositAmount, setDepositAmount] = useState(null);

  const [withdrawAccountId, setWithdrawAccountId] = useState(null);
  const [withdrawAmount, setWithdrawAmount] = useState(null);

  const [senderAccountId, setSenderAccountId] = useState(null);
  const [recipientAccountId, setRecipientAccountId] = useState(null);
  const [transferAmount, setTransferAmount] = useState(null);

  const [outgoingTransfersAccoundId, setOutgoingTransfersAccoundId] = useState(null);
  const [outgoingTransfers, setOutgoingTransfers] = useState([]);

  async function api(path, options) {
    const res = await fetch(path, options);
    if (!res.ok) {
      const text = await res.text();
      throw new Error(text || res.statusText);
    }
    return res.status !== 204 ? res.json() : undefined;
  }

  async function refresh() {
    try {
      setError(null);
      const data = await api('/api/accounts/list');
      setAccounts(data);
    } catch (e) {
      setError(parseErr(e));
    }
  }

  useEffect(() => { refresh(); }, []);

  function parseErr(e) {
    try {
      const o = JSON.parse(e.message);
      return o.detail;
    } catch {
      return String(e.message || e);
    }
  }

  async function onCreate() {
    try {
      await api('/api/accounts/create', {
        method: 'POST',
        headers: {'Content-Type':'application/json'},
        body: JSON.stringify({firstName: firstName, lastName: lastName})
      });
      setFirstName(''); setLastName('');
      await refresh();
    } catch (err) { setError(parseErr(err)); }
  }

  async function onDeposit() {
    if (!depositAccountId) return;
    try {
      await api(`/api/accounts/deposit/${depositAccountId}`, {
        method: 'POST',
        headers: {'Content-Type':'application/json'},
        body: JSON.stringify({ amount: depositAmount })
      });
      setDepositAmount('');
      await refresh();
    } catch (err) {
        setError(parseErr(err));
    }
  }

  async function onWithdraw() {
    if (!withdrawAccountId) return;
    try {
      await api(`/api/accounts/withdraw/${withdrawAccountId}`, {
        method: 'POST',
        headers: {'Content-Type':'application/json'},
        body: JSON.stringify({ amount: withdrawAmount })
      });
      setWithdrawAmount('');
      await refresh();
    } catch (err) {
        setError(parseErr(err));
    }
  }

  async function onTransfer() {
    if (!senderAccountId || !recipientAccountId) return;
    try {
      await api(`/api/accounts/transfer`, {
        method: 'POST',
        headers: {'Content-Type':'application/json'},
        body: JSON.stringify({ fromAccountId: senderAccountId,  toAccountId: recipientAccountId, amount: transferAmount })
      });
      setTransferAmount('');
      setSenderAccountId('');
      setRecipientAccountId('');
      await refresh();
    } catch (err) {
        setError(parseErr(err));
    }
  }

  async function onLoadOutgoingTransfers() {
    try {
      const data = await api(`api/accounts/outgoingTransfers/${outgoingTransfersAccoundId}`);
      console.log(data);
      setOutgoingTransfers(data);
    } catch (err) {
        setError(parseErr(err));
    }
  }

  return (
    <div className="container">
      <h1>Fast &amp; Reckless Bank</h1>
      {error && <div className="error">{error}</div>}

      <section className="card">
        <h2>Create Account</h2>
        <div className="row">
          <input placeholder="First name" value={firstName} onChange={e=>setFirstName(e.target.value)} />
          <input placeholder="Last name" value={lastName} onChange={e=>setLastName(e.target.value)} />
          <button onClick={onCreate}>Create</button>
        </div>
      </section>

      <section className="card">
        <h2>Accounts</h2>
        <button onClick={refresh}>Refresh</button>
        <div className="list-disc">
          {accounts.map(acc => (
            <div key={acc.id} className='acc'>
              <div className="acc-head">
                <div><strong>ID: </strong> {acc.id}</div>
                <div><strong>Owner: </strong>{acc.owner.firstName} {acc.owner.lastName}</div>
                <div><strong>Balance: </strong>{acc.balance}</div>
              </div>
            </div>
          ))}
        </div>
      </section>

      <section className="card">
        <h2>Deposit</h2>
        <div className="row">
          <input placeholder="Account ID" value={depositAccountId} onChange={e=>setDepositAccountId(Number(e.target.value))} />
          <input placeholder="Amount (e.g. 5.50)" value={depositAmount} onChange={e=>setDepositAmount(e.target.value)} />
          <button onClick={onDeposit} disabled={!depositAccountId}>Deposit</button>
        </div>
      </section>

      <section className="card">
          <h2>Withdraw</h2>
          <div className="row">
            <input placeholder="Account ID" value={withdrawAccountId} onChange={e=>setWithdrawAccountId(Number(e.target.value))} />
            <input placeholder="Amount (e.g. 5.50)" value={withdrawAmount} onChange={e=>setWithdrawAmount(e.target.value)} />
            <button onClick={onWithdraw} disabled={!withdrawAccountId}>Withdraw</button>
          </div>
      </section>

        <section className="card">
            <h2>Transfer</h2>
            <div className="row">
                <input placeholder="Sender Account ID" value={senderAccountId ?? ''} onChange={e=>setSenderAccountId(e.target.value)} />
              <input placeholder="Recipient Account ID" value={recipientAccountId ?? ''} onChange={e=>setRecipientAccountId(e.target.value)} />
              <input placeholder="Amount (e.g. 5.50)" value={transferAmount} onChange={e=>setTransferAmount(e.target.value)} />
              <button onClick={onTransfer} disabled={!senderAccountId || !recipientAccountId}>Transfer</button>
            </div>
        </section>

      <section className="card">
        <h2>Outgoing transfers</h2>
        <div className="row">
            <input placeholder="Account ID" value={outgoingTransfersAccoundId} onChange={e=>setOutgoingTransfersAccoundId(Number(e.target.value))} />
            <button onClick={onLoadOutgoingTransfers} disabled={!outgoingTransfersAccoundId}>Load</button>
        </div>
        <div className="list-disc">
            <table>
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Recipient</th>
                        <th>Amount</th>
                        <th>Timestamp</th>
                    </tr>
                </thead>
                <tbody>
                  {outgoingTransfers.map((t, i)=>(
                    <tr key={i}>
                      <td>{i + 1}</td>
                      <td>{t.toAccountId}</td>
                      <td>{t.amount}</td>
                      <td>{t.timestamp}</td>
                    </tr>
                  ))}
                  </tbody>
            </table>
        </div>
      </section>
    </div>
  );
}

const root = ReactDOM.createRoot(document.getElementById('root'));
root.render(<App />);