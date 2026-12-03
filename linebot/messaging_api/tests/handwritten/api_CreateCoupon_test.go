package tests

import (
	"encoding/json"
	"fmt"
	"net/http"
	"net/http/httptest"
	"reflect"
	"testing"

	"github.com/line/line-bot-sdk-go/v8/linebot/messaging_api"
)

func TestCreateCoupon_ItShouldCorrectlySendRequestBody(t *testing.T) {
	for _, tt := range []struct {
		name                string
		endTimestamp        int64
		acquireEndTimestamp int64
		expirationDay       int32
		periodJSON          string
	}{
		{name: "fixed end", endTimestamp: 1700000000, periodJSON: `"endTimestamp": 1700000000,`},
		{name: "acquisition deadline and expiration", acquireEndTimestamp: 1700000000, expirationDay: 30, periodJSON: `"acquireEndTimestamp": 1700000000, "expirationDay": 30,`},
		{name: "expiration only", expirationDay: 365, periodJSON: `"expirationDay": 365,`},
		{name: "no period fields"},
	} {
		t.Run(tt.name, func(t *testing.T) {
			expectedJSON := fmt.Sprintf(`{
				"acquisitionCondition": {"type": "lottery", "lotteryProbability": 50, "maxAcquireCount": 1000},
				"barcodeImageUrl": "https://example.com/barcode.png",
				"couponCode": "UNIQUECODE123",
				"description": "Get 100 Yen off your purchase",
				%s
				"imageUrl": "https://example.com/image.png",
				"maxUseCountPerTicket": 1,
				"startTimestamp": 1600000000,
				"title": "100 Yen OFF",
				"usageCondition": "Minimum purchase of 500 Yen",
				"reward": {"type": "discount", "priceInfo": {"type": "fixed", "fixedAmount": 100}},
				"visibility": "PUBLIC",
				"timezone": "ASIA_TOKYO"
			}`, tt.periodJSON)
			var expectedBody map[string]any
			if err := json.Unmarshal([]byte(expectedJSON), &expectedBody); err != nil {
				t.Fatal(err)
			}

			server := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
				if r.Method != http.MethodPost || r.URL.Path != "/v2/bot/coupon" {
					t.Errorf("Expected POST /v2/bot/coupon, got %s %s", r.Method, r.URL.Path)
				}
				var gotBody map[string]any
				if err := json.NewDecoder(r.Body).Decode(&gotBody); err != nil {
					t.Error(err)
				}
				if !reflect.DeepEqual(gotBody, expectedBody) {
					t.Errorf("Expected request body %v, got %v", expectedBody, gotBody)
				}
				w.Header().Set("Content-Type", "application/json")
				fmt.Fprint(w, `{"couponId":"COUPON_ID_1"}`)
			}))
			defer server.Close()

			client, err := messaging_api.NewMessagingApiAPI("channelToken", messaging_api.WithEndpoint(server.URL))
			if err != nil {
				t.Fatal(err)
			}
			req := &messaging_api.CouponCreateRequest{
				AcquisitionCondition: &messaging_api.LotteryAcquisitionConditionRequest{LotteryProbability: 50, MaxAcquireCount: 1000},
				BarcodeImageUrl:      "https://example.com/barcode.png",
				CouponCode:           "UNIQUECODE123",
				Description:          "Get 100 Yen off your purchase",
				EndTimestamp:         tt.endTimestamp,
				AcquireEndTimestamp:  tt.acquireEndTimestamp,
				ExpirationDay:        tt.expirationDay,
				ImageUrl:             "https://example.com/image.png",
				MaxUseCountPerTicket: 1,
				StartTimestamp:       1600000000,
				Title:                "100 Yen OFF",
				UsageCondition:       "Minimum purchase of 500 Yen",
				Reward: &messaging_api.CouponDiscountRewardRequest{
					PriceInfo: &messaging_api.DiscountFixedPriceInfoRequest{FixedAmount: 100},
				},
				Visibility: messaging_api.CouponCreateRequestVISIBILITY_PUBLIC,
				Timezone:   messaging_api.CouponCreateRequestTIMEZONE_ASIA_TOKYO,
			}
			resp, result, err := client.CreateCouponWithHttpInfo(req)
			if err != nil {
				t.Fatal(err)
			}
			if resp.StatusCode != http.StatusOK || result.CouponId != "COUPON_ID_1" {
				t.Errorf("Expected 200 and COUPON_ID_1, got %d and %s", resp.StatusCode, result.CouponId)
			}
		})
	}
}
