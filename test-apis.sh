#!/bin/bash

# Configuration
# Assuming nodePort 30080 is exposed or we port-forward.
# Change this if you are running Keploy outside Kind. If port-forwarding:
APP_URL="http://localhost:8080"
echo "Testing against $APP_URL"

echo "----------------------------------------"
echo "Sending requests to hit EXACTLY 3 endpoints out of 8."
echo "This guarantees <100% schema coverage."
echo "Missed endpoints will be red in the UI."
echo "----------------------------------------"

# 1. Health check
echo -e "\n[GET] /api/health"
curl -s "$APP_URL/api/health"

# 2. List all products
echo -e "\n\n[GET] /api/products"
curl -s "$APP_URL/api/products"

# 3. Create a product
echo -e "\n\n[POST] /api/products"
curl -s -X POST "$APP_URL/api/products" \
  -H "Content-Type: application/json" \
  -d '{"name": "Mechanical Keyboard", "price": 149.99, "category": "Electronics"}'

echo -e "\n\n----------------------------------------"
echo "Done! The following endpoints were intentionally SKIPPED:"
echo " - GET    /api/products/{id}"
echo " - DELETE /api/products/{id}"
echo " - GET    /api/products/random"
echo " - GET    /api/timestamp"
echo " - GET    /api/uuid"
echo "Coverage UI will highlight these in red!"
echo "----------------------------------------"
