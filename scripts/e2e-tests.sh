#!/bin/bash

# Integration Tests for Cash-Flow System
# (this is proto-test-framework to fit in time-frame, the ideal is to use a proper tool like Postman, etc)

# Currently only 1 test case covering the critical flow:
# 1. calculates previous transaction sum
# 2. creates 5 random 1-100 value credit transactions
# 3. creates 5 random 1-50 value debit transactions
# 4. calculates current transaction sum
# 5. gets current consolidated balance
# 6. Asserts transactions are executed up to 5/s or 200ms latency (consindering sync call)
# 7. Asserts final balance matches with previous and new transactions sum
# 8. Asserts final balance matches with expected value

# ATTENTION:
# Requires jq for validating JSONs:
# brew install jq
# sudo apt-get install jq

set -e

################################################################################
### CONFIG ###
# txn = transaction, dcb = daily consolidated balance 

TXN_PORT=8080
DCB_PORT=8081
TXN_PATH="http://localhost:${TXN_PORT}"
DCB_PATH="http://localhost:${DCB_PORT}"
JWT="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJleGFtcGxlIiwicm9sZXMiOlsiVFhOX1ZJRVdFUiIsIlRYTl9FRElUT1IiLCJEQ0JfVklFV0VSIl19.AftJJF7k6xbXmBz-Qi-VxI27vsrMT_hYKfgbWBWiKjE"
HEADERS=(-H "Authorization: Bearer ${JWT}" -H "Content-Type: application/json")

PAGE_SIZE=200 # Using 200 to allow up to 20 executions of this script

################################################################################
### AUXILIARY ###

log() {
  echo "* $1"
}

success() {
  echo "✅ $1\n"
}

fail() {
  echo "❌ $1\n"
  exit 1
}

now_iso() {
  date -u +"%Y-%m-%dT%H:%M:%S.000Z"
}

calculate_txn_sum() {
  local response="$1"
  echo "$response" | jq '
    map(
      if .type == "DEBIT" then
        -(.amount)
      else
        .amount
      end
    ) | add // 0
  '
}

################################################################################
### API FUNCTIONS ###

# POST /transactions
post_transaction() {
  local description=$1
  local type=$2
  local amount=$3
  local sent_at=$(now_iso)

  curl -s -X POST "${TXN_PATH}/transactions" \
    "${HEADERS[@]}" \
    -d "{
      \"description\": \"${description}\",
      \"type\": \"${type}\",
      \"amount\": ${amount},
      \"sent_at\": \"${sent_at}\"
    }"
}

# GET /transactions
get_transactions() {
  curl -s -X GET "${TXN_PATH}/transactions?page=0&size=${PAGE_SIZE}" \
    -H "Authorization: Bearer ${JWT}"
}

# GET /consolidations
get_consolidation() {
  curl -s -X GET "${DCB_PATH}/consolidations" \
    -H "Authorization: Bearer ${JWT}"
}

################################################################################
### TEST CASES ###

# Essential Integration
test_essential_integration() {
  log "Running test_essential_integration..."

  # Get PREVIOUS transactions sum
  local txn_prev_response=$(get_transactions)
  local txn_prev_sum=$(calculate_txn_sum "$txn_prev_response")
  log "Previous transaction sum: ${txn_prev_sum}"

  local total_post_time_start=$(date +%s)
  local expected_sum=0
  expected_sum=$(echo "$expected_sum + $txn_prev_sum" | bc)

  # Create 5 CREDIT transactions
  for i in {1..5}; do
    local amount=$(( (RANDOM % 100) + 1 )) # 1..100
    expected_sum=$(echo "$expected_sum + $amount" | bc)
    post_transaction "txn-credit-$i" "CREDIT" $amount # > /dev/null
    echo ""
  done
  # Create 5 DEBIT transactions
  for i in {1..5}; do
    local amount=$(( (RANDOM % 50) + 1 )) # 1..50
    expected_sum=$(echo "$expected_sum - $amount" | bc)
    post_transaction "txn-debit-$i" "DEBIT" $amount # > /dev/null
    echo ""
  done

  local total_post_time_end=$(date +%s)
  local total_post_time=$((total_post_time_end - total_post_time_start))

  log "Total POST time: ${total_post_time}s (value as integer seconds, 0 means < 1s)"

  # Assert time <= 2 seconds (10txn/2s = 5 txn/s = 200ms per txn)
  if [ "$total_post_time" -gt 2 ]; then
    fail "POST operations took too long (${total_post_time}s > 2s)"
  else
    success "POST performance OK (10 txn <= 2s)"
  fi

  # Wait for eventual consistency
  log "Waiting for consolidation..."
  sleep 3

  # Get transactions sum
  local txn_response=$(get_transactions)
  local txn_sum=$(calculate_txn_sum "$txn_response")

  # Get consolidation final balance
  local cons_response=$(get_consolidation)
  local final_balance=$(echo "$cons_response" | jq '.final_balance')

  # Format number to 2 decimals
  expected_sum=$(printf "%.2f" "$expected_sum")
  txn_sum=$(printf "%.2f" "$txn_sum")
  final_balance=$(printf "%.2f" "$final_balance")

  log "Expected sum: ${expected_sum}"
  log "Transaction sum: ${txn_sum}"
  log "Final balance: ${final_balance}"

  # Assert post txn and final balance match
  if [ "$txn_sum" != "$final_balance" ]; then
    fail "Mismatch between transaction sum and final balance"
  else
    success "Final balance match with transaction sum"
  fi

  # Assert expected value and final balance match
  if [ "$expected_sum" != "$final_balance" ]; then
    fail "Mismatch between transaction sum and final balance"
  else
    success "Final balance match with expected value"
  fi

  success "test_essential_integration PASSED 🎉"
}

################################################################################
### MAIN ###

test_essential_integration
