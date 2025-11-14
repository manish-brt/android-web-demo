package com.manish.webviewdemo.constant

object JSScript {

    const val UPLOAD_COMPLETE_JS = """
(function() {
    // Check if jQuery is loaded (it is on the demo site)
    if (typeof jQuery !== 'undefined') {
        // Listen for the 'fileuploadalways' event on the main upload form
        // Note: The selector '#fileupload' is specific to the blueimp demo site.
        jQuery('#fileupload').on('fileuploadalways', function (e, data) {
            
            var fileName = 'Unknown File';
            var bytes = 0;
            
            // Try to extract file details from the data object
            if (data.files && data.files.length > 0) {
                fileName = data.files[0].name;
                bytes = data.files[0].size || 0;
            }
            
            // Check if the Android bridge object exists
            if (window.Android) {
                // Call the native function with the results
                window.Android.showUploadCompleteNotification(fileName, bytes);
                console.log("JS: Upload complete, native notification triggered.");
            }
        });
    }
})();
"""

}