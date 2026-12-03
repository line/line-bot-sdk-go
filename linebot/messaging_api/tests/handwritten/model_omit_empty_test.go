package tests

import (
	"encoding/json"
	"reflect"
	"testing"

	"github.com/line/line-bot-sdk-go/v8/linebot/insight"
	"github.com/line/line-bot-sdk-go/v8/linebot/messaging_api"
)

func TestOmitEmptyPolicyPreservesOtherNumericValues(t *testing.T) {
	for _, tt := range []struct {
		name         string
		value        any
		expectedJSON string
	}{
		{
			name: "required epoch zero and negative use count",
			value: &messaging_api.CouponCreateRequest{
				AcquisitionCondition: &messaging_api.NormalAcquisitionConditionRequest{},
				MaxUseCountPerTicket: -1,
				StartTimestamp:       0,
				Title:                "Unlimited",
				Visibility:           messaging_api.CouponCreateRequestVISIBILITY_PUBLIC,
				Timezone:             messaging_api.CouponCreateRequestTIMEZONE_ASIA_TOKYO,
			},
			expectedJSON: `{"acquisitionCondition":{"type":"normal"},"maxUseCountPerTicket":-1,"startTimestamp":0,"title":"Unlimited","visibility":"PUBLIC","timezone":"ASIA_TOKYO"}`,
		},
		{
			name:         "Flex explicit zero",
			value:        &messaging_api.FlexFiller{Flex: 0},
			expectedJSON: `{"type":"filler","flex":0}`,
		},
		{
			name:         "zero coordinates",
			value:        &messaging_api.RichMenuBounds{X: 0, Y: 0, Width: 100, Height: 100},
			expectedJSON: `{"x":0,"y":0,"width":100,"height":100}`,
		},
		{
			name:         "existing positive minimum omission",
			value:        &messaging_api.Limit{UpToRemainingQuota: true},
			expectedJSON: `{"upToRemainingQuota":true,"forbidPartialDelivery":false}`,
		},
		{
			name:         "existing unconfigured int64 behavior",
			value:        &messaging_api.RichMenuSize{},
			expectedJSON: `{"width":0,"height":0}`,
		},
		{
			name:         "floating point zero",
			value:        &insight.GenderTile{Percentage: 0},
			expectedJSON: `{"percentage":0}`,
		},
	} {
		t.Run(tt.name, func(t *testing.T) {
			body, err := json.Marshal(tt.value)
			if err != nil {
				t.Fatal(err)
			}
			var got, expected map[string]any
			if err := json.Unmarshal(body, &got); err != nil {
				t.Fatal(err)
			}
			if err := json.Unmarshal([]byte(tt.expectedJSON), &expected); err != nil {
				t.Fatal(err)
			}
			if !reflect.DeepEqual(got, expected) {
				t.Errorf("Expected JSON %s, got %s", tt.expectedJSON, body)
			}
		})
	}
}
