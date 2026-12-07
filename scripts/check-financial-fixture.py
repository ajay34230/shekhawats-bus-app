#!/usr/bin/env python3
"""Independently check the design fixture; not an Android ledger test."""
import json
from collections import defaultdict
from pathlib import Path

path = Path(__file__).resolve().parent.parent / 'docs/blueprint/FINANCIAL_FIXTURE.json'
fixture = json.loads(path.read_text(encoding='utf-8'))
def require(condition, message):
    if not condition:
        raise AssertionError(message)

balances = defaultdict(int)
seen_ids = set()
events = {}
total_debit = total_credit = 0
for entry in fixture['entries']:
    if entry['id'] in seen_ids:
        raise AssertionError(f'Duplicate fixture event: {entry["id"]}')
    seen_ids.add(entry['id'])
    events[entry['id']] = entry
    debit, credit = entry['debit'], entry['credit']
    if sum(debit.values()) != sum(credit.values()):
        raise AssertionError(f"Unbalanced journal entry: {entry['id']}")
    total_debit += sum(debit.values())
    total_credit += sum(credit.values())
    for account, amount in debit.items():
        if type(amount) is not int or amount <= 0:
            raise AssertionError(f'Invalid debit: {entry["id"]}')
        balances[account] += amount
    for account, amount in credit.items():
        if type(amount) is not int or amount <= 0:
            raise AssertionError(f'Invalid credit: {entry["id"]}')
        balances[account] -= amount
if sum(balances.values()) != 0:
    raise AssertionError('Trial balance does not reconcile')
require(total_debit == total_credit == 270000, 'Unexpected journal turnover')
require(sum(value for value in balances.values() if value > 0) == 175000,
        'Unexpected trial-balance debit total')
require(set(events) == {'opening', 'cashFares', 'pendingUpi', 'otherCashIncome',
                        'cashRefund', 'cashFuel', 'maintenanceCredit', 'bankDeposit'},
        'Unexpected fixture events')
expected = fixture['expectedPaise']
derived = {'OperatingProfit', 'NetFareRevenue', 'TotalEarnedRevenue',
           'DirectOperatingExpenses', 'ConfirmedCashCollectionNetRefund', 'CashVariance'}
if set(balances) != set(expected) - derived:
    raise AssertionError('Fixture account set does not match the expected trial balance')
for account in balances:
    if balances[account] != expected[account]:
        raise AssertionError(f'{account}: {balances[account]} != {expected[account]}')
fare = -balances['FareRevenue'] - balances['FareRefundContraRevenue']
earned = fare - balances['OtherRevenue']
expense = balances['FuelExpense'] + balances['MaintenanceExpense']
profit = earned - expense
require(fare == expected['NetFareRevenue'], 'Net fare revenue mismatch')
require(earned == expected['TotalEarnedRevenue'], 'Total earned revenue mismatch')
require(expense == expected['DirectOperatingExpenses'], 'Direct expense mismatch')
if profit != expected['OperatingProfit']:
    raise AssertionError(f'Operating profit: {profit}')
def cash_effect(event_id):
    entry = events[event_id]
    return entry['debit'].get('Cash:Conductor', 0) - entry['credit'].get('Cash:Conductor', 0)

confirmed = sum(cash_effect(id_) for id_ in ('cashFares', 'otherCashIncome', 'cashRefund'))
if confirmed != expected['ConfirmedCashCollectionNetRefund']:
    raise AssertionError('Confirmed cash collection mismatch')
cash = sum(cash_effect(id_) for id_ in events)
if cash != balances['Cash:Conductor'] or cash - fixture['countedCashPaise'] != expected['CashVariance']:
    raise AssertionError('Drawer reconciliation mismatch')
require(events['pendingUpi']['debit'] == {'UPIClearingReceivable': expected['UPIClearingReceivable']},
        'Pending UPI was not recorded as receivable')
require(-balances['AccountsPayable'] == 15000, 'Payable mismatch')
require(events['bankDeposit']['debit'] == {'BankDepositClearing': 50000}
        and events['bankDeposit']['credit'] == {'Cash:Conductor': 50000},
        'Deposit is not an asset transfer')
print(f'{len(events)} balanced journal entries; trial balance 0; '
      f'cash ₹{cash // 100}; profit ₹{profit // 100}; '
      f'pending UPI ₹{balances["UPIClearingReceivable"] // 100}')
